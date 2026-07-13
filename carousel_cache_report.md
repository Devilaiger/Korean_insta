# Carousel & Caching System Investigation Report

This report presents a detailed analysis of the caching and refresh systems in the **Seoul Entertainments** app, specifically addressing why the Home page Carousel (preview banner) takes too much time to load, and verifying whether per-section, per-page data is correctly cached and refreshed in the background.

---

## Executive Summary

| Caching Component | Status | Description |
| :--- | :---: | :--- |
| **Per-Section Layout Caching** | **Working** | Page layout groups and lists of `SearchResponse` cards are cached per-tab on disk (`home_tab_cache_$tabIndex.bin`) and loaded instantly. |
| **Carousel (Preview Banner) Caching** | ❌ **Broken** | Carousel `LoadResponse` metadata is **never saved to disk**. It exists only in memory and is lost on every app restart. |
| **Cache Refresh / Invalidation** | ❌ **Flawed** | Because Carousel data is not cached, the app detects the cache as incomplete on startup and **always bypasses the 5-minute disk TTL**, forcing a foreground network reload. |
| **Background Synchronization** | ⚠️ **Incomplete** | `HomeSyncWorker` runs in the background to update list caches, but it **completely ignores** pre-fetching the Carousel data. |
| **Image Caching** | **Working** | Coil is correctly configured with a 512 MB disk cache and a 10% heap memory cache. |

---

## 1. Current Caching Architecture

### A. Per-Section Disk Cache
The home screen caches its tab rows on disk in a private binary format. Inside [HomeViewModel.kt](file:///c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/app/src/main/java/com/seoulentertainment/app/ui/home/HomeViewModel.kt) and [HomeSyncWorker.kt](file:///c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/app/src/main/java/com/seoulentertainment/app/ui/home/HomeSyncWorker.kt), the methods `saveTabCache` and `loadTabCache` serialize and deserialize the homepage structure:
- **Cache Path**: `context.filesDir/home_tab_cache_$tabIndex.bin` (tabs 0 to 4 corresponding to Korean, Asian, Anime, Hollywood, KTV).
- **Stored Data**: Section name, page number, `hasNext` flag, and list of `SearchResponse` items (including name, url, apiName, type, posterUrl, ID, quality, and rating/score).

### B. In-Memory Tab State
Tab state is kept in memory via `HomeViewModel.TabState`:
```kotlin
class TabState(
    val tabIndex: Int,
    val consolidatedRows: CopyOnWriteArrayList<HomePageList> = CopyOnWriteArrayList(),
    val expandable: MutableMap<String, ExpandableHomepageList> = java.util.Collections.synchronizedMap(mutableMapOf()),
    val previewResponses: CopyOnWriteArrayList<LoadResponse> = CopyOnWriteArrayList(), // <-- Carousel items
    val previewResponsesAdded: MutableSet<String> = java.util.Collections.synchronizedSet(mutableSetOf()),
    var currentShuffledList: List<SearchResponse> = listOf(),
    var isLoaded: Boolean = false,
    var isLoading: Boolean = false,
    var errorString: String? = null,
    var lastRefreshTime: Long = 0L
)
```

### C. Image Cache
Images are cached by Coil, which is configured in [ImageModuleCoil.kt](file:///c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/app/src/main/java/com/seoulentertainment/app/ui/home/ImageModuleCoil.kt):
- **Memory Cache**: `MemoryCache.Builder().maxSizePercent(context, 0.1)` (allocates 10% of the app heap size).
- **Disk Cache**: Located at `cacheDir/cs3_image_cache` with a maximum size of **512 MB** or 4% of available storage.
- **Policy**: Both network and disk caching policies are explicitly `ENABLED`.

---

## 2. Why the Carousel Loads Slowly (The Bottlenecks)

Our research into the home screen lifecycle revealed three distinct bugs that combine to cause the slow Carousel loading times:

### 1. Carousel Metadata is Never Persisted to Disk
In `saveTabCache`, only `state.expandable` (the rows of cards below the carousel) is serialized. `state.previewResponses` (the Carousel details) is omitted entirely.
- When the app is launched or a tab is clicked for the first time in a session, `loadTabCache` loads the lists from disk, but `state.previewResponses` is left **empty**.

### 2. The Cache Invalidation Condition is Looped
In `HomeViewModel.kt` (`selectTab` method), the decision to trigger a foreground network reload is governed by this condition:
```kotlin
val shouldRefresh = (System.currentTimeMillis() - state.lastRefreshTime > 300000L 
                    || state.expandable.isEmpty() 
                    || state.previewResponses.isEmpty()) && !state.isLoading
```
- Because `state.previewResponses` is **always empty** on startup, `shouldRefresh` evaluates to `true` on every cold launch.
- **The Bug**: This bypasses the 5-minute cache TTL entirely. Even if the sections were cached 10 seconds ago, the app forces a network refresh because it sees the carousel as missing.

### 3. Synchronous Foreground Detail Loading (Up to 5s Delay)
When a refresh is triggered, `loadTabContentInternal` loads the lists and then generates the carousel:
```kotlin
val addItems = randomItems.take(3)
val previewAdd = addItems.amap { item ->
    val providerApi = getApiFromNameNull(item.apiName)
    if (providerApi != null) {
        try {
            kotlinx.coroutines.withTimeoutOrNull(5000L) {
                APIRepository(providerApi).load(item.url)
            }
        } catch (e: Exception) { null }
    } else null
}.mapNotNull { ... }
```
- **The Bottleneck**: `SearchResponse` only has card-level fields (like name, poster). The Carousel needs high-res backdrop images, descriptions, tags, and logo URLs, which only exist in a full `LoadResponse`. 
- To get this, the app makes up to **3 concurrent network calls** using `APIRepository.load` to scrape the details page of those 3 movies/shows on the fly.
- These network requests are slow, blocking, and subject to a **5-second timeout** per request. The Carousel remains blank with a spinner until these requests complete.

### 4. Background Sync Does Not Cache the Carousel
The background worker `HomeSyncWorker` is triggered on app launch/foregrounding. While it correctly queries APIs and populates the disk cache for tab sections, it does not fetch the carousel elements or update `previewResponses`.

---

## 3. Proposed Optimization Plan

To make the Carousel load instantly (under **50ms**), we need to update the serialization and background workers. Here is the step-by-step implementation plan:

### Step 1: Extend Disk Serialization to Include Carousel Data
We will modify the binary format in `saveTabCache` and `loadTabCache` (in both `HomeViewModel.kt` and `HomeSyncWorker.kt`) to save the 3 `LoadResponse` items and the `currentShuffledList`.
- We will serialize key `LoadResponse` fields: `name`, `url`, `apiName`, `type` (as enum name), `posterUrl`, `year`, `plot`, `score` (value), `tags` (as a list of strings), `duration`, `backgroundPosterUrl`, and `logoUrl`.

### Step 2: Fix Cache Refresh Rules
We will change the invalidation condition in `HomeViewModel.selectTab`:
```kotlin
// Only refresh if the overall layout cache is expired (older than 5 minutes) 
// or if we have no data at all.
val shouldRefresh = (System.currentTimeMillis() - state.lastRefreshTime > 300000L 
                    || state.expandable.isEmpty()) && !state.isLoading
```
This preserves the TTL and avoids reloading from the network if a valid disk cache exists.

### Step 3: Implement Carousel Caching in the Background Sync Worker
Modify `HomeSyncWorker` to perform the same carousel loading code:
1. Deduplicate and shuffle the search list.
2. Select 3 items and load their details (`LoadResponse`) concurrently with `amap`.
3. Save the results into the binary cache files.
This ensures the background cache is fully complete, so when the user opens the app, the sections AND the Carousel render instantly.

---

### Verification and Safe Execution
If you approve, I will implement these changes. We will verify:
1. **Compilation**: Ensuring binary serialization handles null values properly.
2. **Speed Test**: Measuring home page load times on a cold boot (targeting <100ms instead of 3000ms+).
3. **Correctness**: Ensuring the carousel updates every 5 minutes in the background and rotates items correctly without repeating.
