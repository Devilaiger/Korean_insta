import os
import re

compat_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\java\com\lagradost\cloudstream3"
base_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\library\src\commonMain\kotlin\com\seoulentertainment\app"
output_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\compat_and_base_imports.txt"

# Regex patterns
package_regex = re.compile(r"^\s*package\s+([a-zA-Z0-9_\.]+)")
decl_regex = re.compile(r"^\s*(?:open\s+|abstract\s+|sealed\s+|data\s+)*(class|interface|object|enum\s+class|typealias)\s+([a-zA-Z0-9_]+)")
fun_regex = re.compile(r"^\s*(?:inline\s+|suspend\s+|fun\s+)+(?:<[^>]+>\s+)?([a-zA-Z0-9_\.\s<>\?]+)\s*\(")
val_regex = re.compile(r"^\s*(?:const\s+|val\s+|var\s+)+([a-zA-Z0-9_]+)")

def extract_exports(root_dir, prefix):
    exports = set()
    for root, dirs, files in os.walk(root_dir):
        for file in files:
            if file.endswith(".kt") or file.endswith(".java") or file.endswith(".android.kt"):
                filepath = os.path.join(root, file)
                try:
                    with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                        current_package = None
                        in_comment = False
                        for line in f:
                            # Handle simple block comments
                            trimmed = line.strip()
                            if trimmed.startswith("/*"):
                                in_comment = True
                            if trimmed.endswith("*/"):
                                in_comment = False
                                continue
                            if in_comment or trimmed.startswith("//"):
                                continue

                            # Package matching
                            pkg_match = package_regex.match(line)
                            if pkg_match:
                                current_package = pkg_match.group(1).strip()
                                continue

                            # Skip if package not found yet
                            if not current_package:
                                continue

                            # Match class, interface, object, etc.
                            decl_match = decl_regex.match(line)
                            if decl_match:
                                decl_type = decl_match.group(1)
                                name = decl_match.group(2)
                                exports.add(f"{current_package}.{name}")
                                continue

                            # Match top-level functions (only if leading whitespace is zero, meaning top-level)
                            if not line.startswith(" ") and not line.startswith("\t"):
                                fun_match = fun_regex.match(line)
                                if fun_match:
                                    raw_name = fun_match.group(1)
                                    # Strip generic brackets like <A> or <A, B>
                                    cleaned = re.sub(r"<[^>]+>", "", raw_name)
                                    cleaned = cleaned.replace(" ", "")
                                    func_name = cleaned.split(".")[-1]
                                    exports.add(f"{current_package}.{func_name}")
                                    continue

                                val_match = val_regex.match(line)
                                if val_match:
                                    exports.add(f"{current_package}.{val_match.group(1)}")
                                    continue
                except Exception as e:
                    print(f"Error reading {filepath}: {e}")
    return exports

compat_exports = extract_exports(compat_dir, "com.lagradost.cloudstream3")
base_exports_library = extract_exports(base_dir, "com.seoulentertainment.app")
base_dir_app = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\java\com\seoulentertainment\app"
base_exports_app = extract_exports(base_dir_app, "com.seoulentertainment.app")

base_exports = base_exports_library | base_exports_app

with open(output_file, "w", encoding="utf-8") as out:
    out.write("==================================================\n")
    out.write("COMPATIBILITY LAYER EXPORTS (com.lagradost.cloudstream3)\n")
    out.write("==================================================\n")
    for exp in sorted(compat_exports):
        out.write(f"{exp}\n")
    out.write("\n\n")
    out.write("==================================================\n")
    out.write("SEOULENTERTAINMENT BASE APP EXPORTS (com.seoulentertainment.app)\n")
    out.write("==================================================\n")
    for exp in sorted(base_exports):
        out.write(f"{exp}\n")

print(f"Successfully exported compatibility and base imports to {output_file}")
print(f"Compat exports count: {len(compat_exports)}")
print(f"Base exports count: {len(base_exports)}")
