# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Seoul Entertainment** (forked from CloudStream) — an extension-based Android media player focused on Korean dramas and Asian content. The app loads video sources via a plugin (extension) system. This fork optimizes for Korean content with custom layout changes and app-level features.

## Build Commands

```bash
# Build debug APK
./gradlew assembleStableDebug

# Build prerelease APK
./gradlew assemblePrereleaseDebug

# Build all extensions (server modules)
./gradlew :Server_for_Korean_insta:<extension-name>:build

# Run unit tests
./gradlew :app:testStableDebugUnitTest

# Run Android instrumented tests
./gradlew :app:connectedStableDebugAndroidTest

# Generate Dokka documentation
./gradlew dokkaGenerate
```

**Note:** JDK 21 is required (set in `gradle.properties`). Compile SDK is 37 (Android 15), min SDK 23, target SDK 37. App version 4.7.0 (code 68).

## Architecture

### Modules

- **`:app`** — Android application (Kotlin + Java). Contains all UI, plugins, network, services, and sync providers.
- **`:library`** — Kotlin Multiplatform library shared between Android and JVM. Contains the core API definitions (MainAPI, data models, network helpers). Used by extension modules.
- **`:docs`** — Dokka documentation aggregator (JVM-only).
- **`Server_for_Korean_insta/`** — ~150+ individual extension modules, each a Gradle subproject producing a `.cs3` plugin file.

### Extension System (Plugins)

Extensions are loaded from `assets/plugins/*.cs3` files. Each extension extends `com.lagradost.cloudstream3.MainAPI` (which wraps `com.seoulentertainment.app.MainAPI`). Extensions provide:
- `search(query)` — search for content
- `load(url)` — load detail page (episodes, metadata)
- `loadLinks(data)` — extract video links
- `getMainPage(page, request)` — homepage sections

Extensions are authored as Kotlin/JVM modules under `Server_for_Korean_insta/`, built into `.cs3` jars, and bundled in `app/src/main/assets/plugins/`. Extension metadata is declared in each module's `build.gradle.kts` via the `cloudstream {}` block (language, description, tvTypes).

### Key Data Models (in `library/src/commonMain/`)

| Model | Purpose |
|---|---|
| `MainAPI` | Abstract base for all content providers/extensions |
| `SearchResponse` | Search result item (poster, title, type, quality) |
| `LoadResponse` | Detail page response (episodes, cast, metadata) |
| `SubtitleFile` | Subtitle track reference |
| `ExtractorLink` | Video stream link with quality/headers |
| `TvType` | Enum: Movie, TvSeries, Anime, AsianDrama, etc. |
| `SearchQuality` | Enum: Cam, HD, BlueRay, FourK, WebRip, etc. |
| `DubStatus` | Enum: Dubbed, Subbed, None |
| `Score` | Rating value class (decimal precision) |
| `HomePageList` | Row of search results on home screen |
| `MainPageRequest` | Request for a homepage section |

### UI Layer (`com.seoulentertainment.app.ui`)

- **MVVM architecture** with `ViewModel` subclasses and `LiveData`/`StateFlow`
- **HomeFragment** — main screen with horizontal category rows, uses `HomeViewModel` + `HomeParentItemAdapter`/`HomeChildItemAdapter`
- **ResultViewModel2** — detail/result view with episode loading, link extraction
- **Player** — ExoPlayer/Media3-based with subtitle support, gesture controls, chromecast
- **Download** — download management with queue service, progress tracking
- **Library** — bookmarks/watching history with poster grid
- **Account** — sync providers (AniList, MAL, Kitsu, Simkl, LocalList)
- **Search** — merged search across all enabled providers

### Key Services

- `DownloadQueueService` — foreground service managing download queue
- `BackupWorkManager` — periodic backups
- `SubscriptionWorkManager` — subscription/sync management
- `HomeSyncWorker` — background home screen data refresh
- `PluginManager` — loads/unloads `.cs3` extension files

### Network Layer

- `nicehttp` library for HTTP requests
- DDoS guard bypass utility
- DNS-over-HTTPS providers
- Custom SSL trust manager
- Recaptcha token generation helpers in APIHolder

### Sync Providers (Tracking)

Supports: AniList, MyAnimeList (MAL), Kitsu, Simkl, LocalList. Watch status syncing with `WatchType` enum (Watching, Completed, OnHold, Dropped, PlanToWatch).

### Extension Development

Each extension under `Server_for_Korean_insta/` is a standalone Gradle module. Example extension build.gradle.kts:
```kotlin
version = 12
cloudstream {
    language = "ko"
    description = "Korean dramas and movies"
    authors = listOf("SeoulEntertainment")
    status = 1  // 1=Working, 2=InMaintenance, 3=Broken, 4=Untested
    tvTypes = listOf("TvSeries", "Movie")
    iconUrl = "https://example.com/favicon.ico"
}
```

Extensions use `com.lagradost.cloudstream3` package with builder methods:
- `newMovieSearchResponse()` / `newTvSeriesSearchResponse()` / `newAnimeSearchResponse()`
- `newEpisode()` / `newSubtitleFile()`
- `newExtractorLink()`

### Important Constraints

- This is a **fork** focused on Korean dramas. Changes should not break existing extension compatibility.
- Extensions from third-party repos update at runtime — don't assume you can modify them.
- Only `Server_for_Korean_insta/SomeTVProvider` is fully under our control.
- Built extensions (`.cs3` files) in `app/src/main/assets/plugins/` are compiled from the `Server_for_Korean_insta/` modules.
- When editing, read 50 lines above and below context to understand dependency chains.
