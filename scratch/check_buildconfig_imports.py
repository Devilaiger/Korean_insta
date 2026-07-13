import os
import re

workspace_base = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
modules = ["FullMatchShows", "KatMovieHDProvider", "Pelisplushd", "ShowFlixProvider", "Subsplease", "WebCric", "CinemaCity", "CineStream"]

print("Checking BuildConfig imports in restored extensions:")
for mod in modules:
    java_dir = os.path.join(workspace_base, mod, "src", "main", "java")
    if not os.path.exists(java_dir):
        continue
        
    found_imports = set()
    for root, dirs, files in os.walk(java_dir):
        for f in files:
            if f.endswith(".java"):
                with open(os.path.join(root, f), "r", encoding="utf-8", errors="ignore") as file:
                    content = file.read()
                    matches = re.findall(r"import\s+([\w\.]+BuildConfig);", content)
                    for m in matches:
                        found_imports.add(m)
                        
    if found_imports:
        print(f" - {mod} imports: {', '.join(found_imports)}")
    else:
        print(f" - {mod} has no BuildConfig imports.")
