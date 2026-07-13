import os

ext_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\extensions_imports.txt"
compat_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\compat_and_base_imports.txt"
official_imports_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\official_cloudstream_imports.txt"
report_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\import_comparison_report.txt"

def load_file_lines(filepath):
    lines = set()
    if os.path.exists(filepath):
        with open(filepath, "r", encoding="utf-8") as f:
            for line in f:
                trimmed = line.strip()
                # Skip headers
                if not trimmed or trimmed.startswith("=") or trimmed.startswith("[") or trimmed.startswith("UNIQUE") or trimmed.startswith("IMPORTS") or trimmed.startswith("COMPATIBILITY") or trimmed.startswith("SEOULENTERTAINMENT") or trimmed.startswith("OFFICIAL"):
                    continue
                # Remove leading spaces for extension files
                lines.add(trimmed.lstrip())
    return lines

ext_imports = load_file_lines(ext_imports_file)
compat_and_base = load_file_lines(compat_imports_file)
official_imports = load_file_lines(official_imports_file)

# Separate compat vs base exports
compat_only = set()
base_only = set()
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
                compat_only.add(trimmed)
            elif current_section == "base":
                base_only.add(trimmed)

# Find missing imports
# Which imports used by extensions are not in our compatibility or base app layer?
missing_from_us = ext_imports - (compat_only | base_only)

# Which imports used by extensions are not in official Cloudstream?
missing_from_official = ext_imports - official_imports

# Which classes are in official Cloudstream but not in our compatibility layer (com.lagradost.cloudstream3)?
# Filter official imports to com.lagradost.cloudstream3
official_cs3 = {x for x in official_imports if x.startswith("com.lagradost.cloudstream3")}
missing_cs3_compat = official_cs3 - compat_only

with open(report_file, "w", encoding="utf-8") as out:
    out.write("==================================================\n")
    out.write("IMPORT COMPARISON REPORT\n")
    out.write("==================================================\n")
    out.write(f"Total Unique Imports used by Extensions: {len(ext_imports)}\n")
    out.write(f"Total Mapped in Compat Layer (com.lagradost.cloudstream3): {len(compat_only)}\n")
    out.write(f"Total Provided in SeoulEntertainment App Layer (com.seoulentertainment.app): {len(base_only)}\n")
    out.write(f"Total classes in Official Cloudstream: {len(official_imports)}\n")
    out.write("\n")
    
    out.write("==================================================\n")
    out.write("1. EXTENSION IMPORTS NOT IN OUR WORKSPACE (COMPAT + BASE) (Potential compile issues)\n")
    out.write("==================================================\n")
    # Filter out standard libraries like java.*, kotlin.*, android.*, kotlinx.coroutines.*, etc.
    filtered_missing = sorted([x for x in missing_from_us if not any(x.startswith(p) for p in ["java.", "kotlin.", "android.", "androidx.", "kotlinx.", "org.jsoup.", "com.fasterxml.", "okhttp3.", "org.json."])])
    out.write(f"Count (excluding standard libraries/frameworks): {len(filtered_missing)}\n\n")
    for imp in filtered_missing:
        out.write(f"{imp}\n")
    out.write("\n")
    
    out.write("==================================================\n")
    out.write("2. EXTENSION IMPORTS NOT PRESENT IN OFFICIAL CLOUDSTREAM\n")
    out.write("==================================================\n")
    filtered_official_missing = sorted([x for x in missing_from_official if not any(x.startswith(p) for p in ["java.", "kotlin.", "android.", "androidx.", "kotlinx.", "org.jsoup.", "com.fasterxml.", "okhttp3.", "org.json."])])
    out.write(f"Count (excluding standard libraries/frameworks): {len(filtered_official_missing)}\n\n")
    for imp in filtered_official_missing:
        out.write(f"{imp}\n")
    out.write("\n")

    out.write("==================================================\n")
    out.write("3. OFFICIAL CLOUDSTREAM CLASSES MISSING FROM OUR COMPATIBILITY LAYER\n")
    out.write("==================================================\n")
    out.write(f"Count: {len(missing_cs3_compat)}\n\n")
    # Just show a subset or sorted list
    for imp in sorted(missing_cs3_compat):
        out.write(f"{imp}\n")

print("Generated comparison report successfully.")
