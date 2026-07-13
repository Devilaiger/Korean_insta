import os

ext_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\extensions_imports.txt"
compat_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\compat_and_base_imports.txt"
official_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\official_cloudstream_imports.txt"

out_ext_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\extensions_core_imports.txt"
out_app_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\app_imports_analysis.md"
out_official_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\official_imports_analysis.md"

def load_clean_lines(filepath):
    lines = []
    if os.path.exists(filepath):
        with open(filepath, "r", encoding="utf-8") as f:
            for line in f:
                trimmed = line.strip()
                if not trimmed or trimmed.startswith("=") or trimmed.startswith("[") or trimmed.startswith("UNIQUE") or trimmed.startswith("IMPORTS") or trimmed.startswith("COMPATIBILITY") or trimmed.startswith("SEOULENTERTAINMENT") or trimmed.startswith("OFFICIAL"):
                    continue
                lines.append(trimmed.lstrip())
    return lines

# File 1: Filtered Extension Imports
ext_lines = load_clean_lines(ext_imports_file)
filtered_ext = [x for x in ext_lines if any(p in x.lower() for p in ["cloudstream", "lagradost", "seoulentertainment"])]

with open(out_ext_file, "w", encoding="utf-8") as out:
    out.write("==================================================\n")
    out.write("CORE CLOUDSTREAM / LAGRADOST / SEOULENTERTAINMENT IMPORTS USED BY EXTENSIONS\n")
    out.write("==================================================\n")
    for imp in sorted(set(filtered_ext)):
        out.write(f"{imp}\n")

# File 2: App Imports and Compatibility README Analysis
compat_lines = []
base_lines = []
if os.path.exists(compat_imports_file):
    with open(compat_imports_file, "r", encoding="utf-8") as f:
        current_section = None
        for line in f:
            trimmed = line.strip()
            if "COMPATIBILITY" in line:
                current_section = "compat"
            elif "SEOULENTERTAINMENT" in line:
                current_section = "base"
            elif trimmed and not trimmed.startswith("="):
                if current_section == "compat":
                    compat_lines.append(trimmed)
                elif current_section == "base":
                    base_lines.append(trimmed)

app_readme_content = f"""# Local App Imports & Compatibility Layer Analysis

This document provides a breakdown and architectural analysis of the imports exposed by the local application modules.

---

## 1. Cloudstream Compatibility Layer (com.lagradost.cloudstream3)
**Total Symbols Mapped: {len(compat_lines)}**

These imports are defined in our `app` module under the original package namespace `com.lagradost.cloudstream3`. This compatibility shim allows old plugins compiled against the official app to run unmodified on our fork.

### How the Mapping Works
* **Bridges / Adapters:** When an extension requests a class like `com.lagradost.cloudstream3.SubtitleFile`, our compatibility layer catches it and maps it.
* **Namespace Redirection:** It acts as a facade, forwarding calls or extending types from the new `com.seoulentertainment.app` namespace.

### Exposed Classes List
```kotlin
{chr(10).join(sorted(set(compat_lines)))}
```

---

## 2. SeoulEntertainment Base App (com.seoulentertainment.app)
**Total Symbols Exposed: {len(base_lines)}**

These are the native imports representing the core engine of our updated base app. It has been reorganized for localized Korean content.

### Role of Base App Library
* **Modernized Models:** Implements the updated data structures like `TvSeriesLoadResponse` and `Episode` natively.
* **Layouts and Features:** Exposes the upgraded presentation layer, stream resolving, and configuration classes.

### Exposed Classes List
```kotlin
{chr(10).join(sorted(set(base_lines)))}
```
"""

with open(out_app_file, "w", encoding="utf-8") as out:
    out.write(app_readme_content)

# File 3: Official App Imports and Analysis
official_lines = load_clean_lines(official_imports_file)

# Categorize official classes
categories = {
    "com.lagradost.cloudstream3 (Core API)": [],
    "com.lagradost.cloudstream3.utils (Utilities)": [],
    "com.lagradost.cloudstream3.extractors (Video Host Extractors)": [],
    "com.lagradost.nicehttp (Network Layer)": [],
    "com.lagradost.cloudstream3.syncproviders (Metadata Sync / Trackers)": [],
    "Other/Third Party Libraries": []
}

for line in official_lines:
    if line.startswith("com.lagradost.cloudstream3.utils"):
        categories["com.lagradost.cloudstream3.utils (Utilities)"].append(line)
    elif line.startswith("com.lagradost.cloudstream3.extractors"):
        categories["com.lagradost.cloudstream3.extractors (Video Host Extractors)"].append(line)
    elif line.startswith("com.lagradost.cloudstream3.syncproviders"):
        categories["com.lagradost.cloudstream3.syncproviders (Metadata Sync / Trackers)"].append(line)
    elif line.startswith("com.lagradost.cloudstream3"):
        categories["com.lagradost.cloudstream3 (Core API)"].append(line)
    elif line.startswith("com.lagradost.nicehttp"):
        categories["com.lagradost.nicehttp (Network Layer)"].append(line)
    else:
        categories["Other/Third Party Libraries"].append(line)

official_readme_content = f"""# Official Cloudstream Contract API & Functionality Analysis

This document analyzes the imports provided by the official Cloudstream app (`jetified-cloudstream.jar`) for extension development.

---

## Architectural Role: How Extensions Interact with Host

Extensions compiled for Cloudstream act as plugins loaded dynamically at runtime. The host application provides a set of contract classes that the extensions compile against and call. Below is the functional analysis of the classes provided by the official app.

---

## 1. Core API (`com.lagradost.cloudstream3`)
**Classes count: {len(categories["com.lagradost.cloudstream3 (Core API)"])}**

These are the fundamental building blocks of any extension.

### Key Classes & Functions:
* **`MainAPI`**: The abstract base class that every provider MUST extend (e.g. `open class MovieBoxProvider : MainAPI()`). It contains provider metadata like `mainUrl`, `name`, `supportedTypes`, and abstract functions:
  * `search(query: String)`: Resolves search results.
  * `load(url: String)`: Loads movie/show details.
  * `loadLinks(...)`: Resolves actual playable stream URLs.
* **`TvType`**: An Enum class determining the content category (`TvSeries`, `Movie`, `Anime`, `AnimeTorrent`, `Live`).
* **`Episode`**: Represents a single episode in a TV show, mapping its name, season, episode number, and unique path/url.
* **`SubtitleFile`**: Holds subtitle source URLs and language attributes.
* **`ExtractorLink`**: A data class holding a resolved video file stream, containing properties like quality (360p, 720p, 1080p), headers, and whether it is M3U8/HLS or MP4.

---

## 2. Network Layer (`com.lagradost.nicehttp`)
**Classes count: {len(categories["com.lagradost.nicehttp (Network Layer)"])}**

Provides `NiceHttp` (also known as `Session`), which is the unified networking library for all extensions.

### Functions:
* **`app.get(url, headers, params)`**: Issues asynchronous GET requests.
* **`app.post(url, headers, data)`**: Issues POST requests.
* **`ResponseParser`**: Automatically deserializes JSON strings into Kotlin data classes.
* **`WebViewResolver`**: Solves Cloudflare browser checks dynamically.

---

## 3. Extractors (`com.lagradost.cloudstream3.extractors`)
**Classes count: {len(categories["com.lagradost.cloudstream3.extractors (Video Host Extractors)"])}**

Contains pre-built decrypters for popular third-party file locker hosts (e.g., `StreamTape`, `MixDrop`, `DoodStream`). Extensions can delegate to these extractors using `loadExtractor(...)` instead of writing custom decryption code.

---

## 4. Utilities (`com.lagradost.cloudstream3.utils`)
**Classes count: {len(categories["com.lagradost.cloudstream3.utils (Utilities)"])}**

Includes helpers to simplify parsing:
* **`M3u8Helper`**: Parses master playlists and returns individual stream quality links.
* **`JsUnpacker`**: Unpacks JavaScript obfuscated with Packer (Dean Edwards).
* **`AppUtils`**: Contains standard JSON parsing wrappers (`parseJson`, `toJson`).

---

## Core Classes List

### com.lagradost.cloudstream3 (Core API)
```kotlin
{chr(10).join(sorted(set(categories["com.lagradost.cloudstream3 (Core API)"])))}
```

### com.lagradost.nicehttp
```kotlin
{chr(10).join(sorted(set(categories["com.lagradost.nicehttp (Network Layer)"])))}
```

### com.lagradost.cloudstream3.utils
```kotlin
{chr(10).join(sorted(set(categories["com.lagradost.cloudstream3.utils (Utilities)"])))}
```
"""

with open(out_official_file, "w", encoding="utf-8") as out:
    out.write(official_readme_content)

print("Generated all files successfully.")
