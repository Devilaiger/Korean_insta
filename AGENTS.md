# Repository Guidelines

## Project Structure & Module Organization

This is a Kotlin/Android Gradle project. Active modules are declared in `settings.gradle.kts`: `:app`, `:library`, and `:docs`.

- `app/src/main/java/com/seoulentertainment/app/` contains app UI, playback, plugin management, sync providers, and services.
- `app/src/main/res/` contains layouts, drawables, values, and launcher resources.
- `app/src/main/assets/plugins/` contains bundled `.cs3` plugin packages.
- `app/src/test/` and `app/src/androidTest/` contain local unit tests and instrumented Android tests.
- `library/src/commonMain`, `library/src/androidMain`, and `library/src/jvmMain` provide shared API/runtime code.
- `Server_for_Korean_insta/` contains provider/plugin source modules. Treat third-party provider code conservatively; prefer app-level fixes unless a provider is owned here.
- `fastlane/metadata/android/` stores localized listing metadata.
- `scratch/` is for temporary investigation artifacts and should not be treated as production source.

## Build, Test, and Development Commands

Run commands from the repository root.

- `.\gradlew.bat assembleStableDebug` builds the stable debug APK.
- `.\gradlew.bat assemblePrereleaseDebug` builds the prerelease debug APK.
- `.\gradlew.bat testStableDebugUnitTest` runs JVM unit tests for the stable debug variant.
- `.\gradlew.bat connectedStableDebugAndroidTest` runs instrumented tests on a device or emulator.
- `.\gradlew.bat lintStableDebug` runs Android lint for the stable debug variant.
- `.\gradlew.bat :app:makeJar` builds the merged classes jar used by plugin tooling.

## Coding Style & Naming Conventions

Use Kotlin-first Android conventions with 4-space indentation. Keep package paths aligned with existing namespaces such as `com.seoulentertainment.app.plugins`. Use `PascalCase` for classes/objects, `camelCase` for functions/properties, and test names ending in `Test`. Prefer existing helpers and compatibility APIs. Read nearby call sites before changing shared playback, repository, plugin, or provider behavior.

## Testing Guidelines

Unit tests use JUnit/Kotlin test under `app/src/test/java`. Instrumented tests use AndroidX test and Espresso under `app/src/androidTest/java`. Add focused tests for parser, subtitle, downloader, repository, and compatibility changes. For plugin/provider changes, verify search, detail loading, and playback/link extraction in a debug build.

## Commit & Pull Request Guidelines

Recent history uses short summaries such as `fixed the playback` and `add some updates for faster loading and scrolling`. Keep commits concise and scoped to one change. Pull requests should include a summary, affected modules/providers, test commands run, linked issues when available, and screenshots or recordings for UI changes.

## Security & Configuration Tips

Do not commit secrets from `local.properties` or signing environment variables. Keep provider changes legal and avoid adding sources that host copyrighted media. Be careful with generated plugin assets: rebuild them intentionally and document the source change that produced them.
