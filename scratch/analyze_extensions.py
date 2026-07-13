import os
import re

extensions_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
output_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\extensions_imports.txt"

imports_dict = {}
all_imports = set()

# Regex to find imports (ignore comments and whitespace)
import_regex = re.compile(r"^\s*import\s+([a-zA-Z0-9_\.]+)")

for root, dirs, files in os.walk(extensions_dir):
    # Skip hidden directories, build folders, node_modules etc.
    if any(p in root.lower() for p in [r"\.git", r"\.gradle", "build", "node_modules", "local-repo"]):
        continue
    
    # Determine the extension name from the path relative to extensions_dir
    rel_path = os.path.relpath(root, extensions_dir)
    parts = rel_path.split(os.sep)
    if not parts or parts[0] == "." or parts[0] == "":
        continue
    ext_name = parts[0]
    
    for file in files:
        if file.endswith(".kt"):
            filepath = os.path.join(root, file)
            try:
                with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                    for line in f:
                        match = import_regex.match(line)
                        if match:
                            imp = match.group(1).strip()
                            all_imports.add(imp)
                            if ext_name not in imports_dict:
                                imports_dict[ext_name] = set()
                            imports_dict[ext_name].add(imp)
            except Exception as e:
                print(f"Error reading {filepath}: {e}")

# Write results
with open(output_file, "w", encoding="utf-8") as out:
    out.write("==================================================\n")
    out.write("UNIQUE IMPORTS ACROSS ALL EXTENSIONS\n")
    out.write("==================================================\n")
    for imp in sorted(all_imports):
        out.write(f"{imp}\n")
    out.write("\n\n")
    out.write("==================================================\n")
    out.write("IMPORTS BY EXTENSION\n")
    out.write("==================================================\n")
    for ext in sorted(imports_dict.keys()):
        out.write(f"\n[{ext}]\n")
        for imp in sorted(imports_dict[ext]):
            out.write(f"  {imp}\n")

print(f"Successfully extracted {len(all_imports)} unique imports to {output_file}")
