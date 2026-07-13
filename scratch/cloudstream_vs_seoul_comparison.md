# Cloudstream vs SeoulEntertainment Architectural Comparison Report

This report compares the official Cloudstream import system against the SeoulEntertainment fork. It highlights what exists in each, functional differences, signature changes, and runtime behavioral details.

---

## 1. Package Name Comparison

| Feature / Package | Official Cloudstream | SeoulEntertainment Fork | Mapping Mechanism |
| :--- | :--- | :--- | :--- |
| **Base Package** | `com.lagradost.cloudstream3` | `com.seoulentertainment.app` | Core package namespace shift |
| **Compatibility** | None (Native) | `com.lagradost.cloudstream3` shims | Redirects old extension imports to base library |
| **Http Client** | `com.lagradost.nicehttp` | `com.lagradost.nicehttp` (delegated) | Proxied to underlying OkHttp client |
| **Base API** | `MainAPI` | `MainAPI` | Extended for Korean drama optimization |

---

## 2. Core Functional Differences in Key Import Classes

### SubtitleFile
* **Official Implementation:**
  ```kotlin
  data class SubtitleFile(
      val lang: String,
      val url: String,
      val isM3u8: Boolean = false,
      // ...
  )
  ```
* **SeoulEntertainment Implementation:**
  In our base app library, the properties were renamed to `langCompat` and `urlCompat`. 
* **How Compatibility Handles It:**
  To prevent compiling errors in extensions, we implemented a custom constructor overload in `SubtitleFile` ([CompatTypes.kt](file:///c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/app/src/main/java/com/lagradost/cloudstream3/CompatTypes.kt)):
  ```kotlin
  // Overload via dummy parameter
  constructor(lang: String, url: String, isM3u8: Boolean = false, @Suppress("UNUSED_PARAMETER") dummy: Unit? = null)
  ```
  This allows extensions using named arguments `(lang = ..., url = ...)` to call it successfully without signature conflicts in the JVM bytecode.

### TvSeriesLoadResponse
* **Official Implementation:**
  The `episodes` list is defined as an immutable `val` list of `Episode`.
* **SeoulEntertainment Implementation:**
  The `episodes` property is defined as a mutable `var` list. This permits dynamic modification of episode metadata/links during Korean Drama processing.

### TraktProvider
* **Official Implementation:**
  Uses a `private val traktClientId: String = BuildConfig.TRAKT_CLIENT_ID`. This is invisible to subclasses.
* **SeoulEntertainment Implementation:**
  Uses `private val traktClientId` matching the official app. This ensures third-party subclasses (such as the `Ultima` extension) can declare their own local `private val traktClientId` without compiler errors.

---

## 3. System Feature Comparison Matrix

| System Component | Official Cloudstream | SeoulEntertainment | Function Difference / Similarity |
| :--- | :--- | :--- | :--- |
| **Extension Loading** | Loads `.cs3` files via custom ClassLoader from GitHub repos | Auto-updates plugins and loads them at startup | Same ClassLoader mechanism, but prioritized for our localized providers |
| **MainAPI Providers** | General-purpose layout with many default categories | Custom layout optimized for Korean Drama and Instagram contents | Layout order and categories are rearranged at the app level |
| **Subtitle Resolving** | Resolves standard text formats (SRT, VTT) | Enhanced support for localized subtitle formats | Similar logic, but with compatibility mapping for older subtitle objects |
| **NiceHttp Session** | Standalone OkHttp wrapper with custom logging | Integrated with App's global WebViewResolver | Similar function, but web requests route through our custom WebView resolver to pass Cloudflare checks |
