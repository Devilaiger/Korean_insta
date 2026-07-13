import os

ext_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\extensions_core_imports.txt"
compat_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\compat_and_base_imports.txt"
official_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\official_cloudstream_imports.txt"

out_mapping_report = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\seoul_compat_mapping_report.md"
out_comparison_report = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\cloudstream_vs_seoul_comparison.md"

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

ext_imports = set(load_clean_lines(ext_imports_file))
official_imports = set(load_clean_lines(official_imports_file))

# Parse compat vs base exports
compat_exports = set()
base_exports = set()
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
                    compat_exports.add(trimmed)
                elif current_section == "base":
                    base_exports.add(trimmed)

# Match mapping
mapped_classes = []
unmapped_classes = []
needed_but_missing = []

# Map based on class name matches (e.g. com.seoulentertainment.app.X to com.lagradost.cloudstream3.X)
for base_cls in sorted(base_exports):
    class_name = base_cls.split(".")[-1]
    # Check if there is a corresponding class in the compat layer
    compat_matches = [x for x in compat_exports if x.endswith("." + class_name) or x.endswith("$" + class_name)]
    if compat_matches:
        mapped_classes.append((base_cls, compat_matches[0]))
    else:
        unmapped_classes.append(base_cls)

# Check which imports the extensions use that are in com.lagradost.cloudstream3 but not in our compat layer
ext_cs3_imports = {x for x in ext_imports if x.startswith("com.lagradost.cloudstream3")}
for ext_imp in sorted(ext_cs3_imports):
    is_covered = False
    for compat_exp in compat_exports:
        if ext_imp == compat_exp or ext_imp.startswith(compat_exp + "."):
            is_covered = True
            break
    if not is_covered:
        needed_but_missing.append(ext_imp)

# Categorize needed_but_missing into Case A (exists in base, unmapped) and Case B (completely missing)
case_a_list = []
case_b_list = []

for ext_imp in needed_but_missing:
    suffix = ext_imp.replace("com.lagradost.cloudstream3", "").strip(".")
    matched_base = None
    if suffix:
        # 1. Try exact suffix match first (works for top-level functions and sub-packages)
        for base_exp in base_exports:
            base_suffix = base_exp.replace("com.seoulentertainment.app", "").strip(".")
            if suffix == base_suffix:
                matched_base = base_exp
                break
        
        # 2. Fall back to class-name/first-component match
        if not matched_base:
            comp1 = suffix.split(".")[0]
            for base_exp in base_exports:
                base_suffix = base_exp.replace("com.seoulentertainment.app", "").strip(".")
                if base_suffix:
                    comp2 = base_suffix.split(".")[0]
                    if comp1 == comp2:
                        matched_base = base_exp
                        break
    
    if matched_base:
        case_a_list.append((ext_imp, matched_base))
    else:
        case_b_list.append(ext_imp)


# Filter unmapped classes to exclude internal UI, database, services, and Instagram features
internal_patterns = ["insta", "instagram", ".ui.", ".ui", "viewmodel", "repository", "database", "service", "auth", "adapter", "viewholder", "glide", "layout", "databinding", "activity", "pref", "widget", "settings", "downloader", "BuildConfig", "MainActivity", "SeoulEntertainmentApp"]
filtered_unmapped = [
    x for x in unmapped_classes 
    if not any(pat in x.lower() for pat in internal_patterns)
]

# ----------------- Generate First Report: seoul_compat_mapping_report.md -----------------
mapping_md = f"""# SeoulEntertainment Base App & Compatibility Layer Mapping Report

This report maps the classes in the `seoulentertainment` base app library to the compatibility layer, identifying what is covered, what is left unmapped, and which classes are missing but required by active extensions.

---

## 1. Mapped Classes
**Count: {len(mapped_classes)}**

These classes in the base app `com.seoulentertainment.app` have a matching compatibility definition in `com.lagradost.cloudstream3`:

| SeoulEntertainment Class | Compatibility Layer Class | Status |
| :--- | :--- | :--- |
{chr(10).join([f"| `{base}` | `{compat}` | Mapped |" for base, compat in mapped_classes])}

---

## 2. Unmapped Base Classes (Filtered to exclude internal app/Instagram components)
**Count: {len(filtered_unmapped)}**

These native base classes in `com.seoulentertainment.app` do not have a compatibility class in `com.lagradost.cloudstream3`. Internal UI/Instagram features, adapters, ViewModels, and services have been filtered out:

```kotlin
{chr(10).join(filtered_unmapped)}
```

---

## 3. Compatibility Imports Needed by Extensions
**Count: {len(needed_but_missing)}**

These are imports used by extensions (targeting `com.lagradost.cloudstream3`) that are **not yet defined/mapped** in our compatibility layer. 

### Case A: Exists in Base App (Unmapped in Compat Layer)
These classes or symbols exist in our base app `com.seoulentertainment.app` but do not have compatibility shims mapped yet. **To fix these, create a mapping in the compatibility layer to forward calls to the matching base class.**

| Extension Expected Import (lagradost) | Matching Base App Class (seoulentertainment) | Status |
| :--- | :--- | :--- |
{chr(10).join([f"| `{lag}` | `{base}` | Unmapped (Needs Bridge) |" for lag, base in case_a_list])}

### Case B: Completely Missing (Does not exist in either layer)
These classes or methods do not exist anywhere in the `seoulentertainment` base app or the compatibility layer. They have been deprecated or deleted from both. **To fix these, either re-introduce their definitions or implement stub definitions in the compatibility layer to prevent runtime crashes.**

```kotlin
{chr(10).join(case_b_list)}
```
"""

with open(out_mapping_report, "w", encoding="utf-8") as out:
    out.write(mapping_md)


# ----------------- Generate Second Report: cloudstream_vs_seoul_comparison.md -----------------
comparison_md = f"""# Cloudstream vs SeoulEntertainment Architectural Comparison Report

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
"""

with open(out_comparison_report, "w", encoding="utf-8") as out:
    out.write(comparison_md)

print("Generated detailed mapping and comparison reports successfully.")
