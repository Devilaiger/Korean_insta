import os

plugins_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
old_str = "com.seoulentertainment.app"
new_str = "com.lagradost.cloudstream3"

count = 0
for root, dirs, files in os.walk(plugins_dir):
    if "SomeTVProvider" in root or "KatMovieHDProvider" in root:
        continue
    # Skip build directories to keep it fast
    if "build" in dirs:
        dirs.remove("build")
    for file in files:
        if file.endswith(".kt") or file.endswith(".kts"):
            filepath = os.path.join(root, file)
            try:
                with open(filepath, "r", encoding="utf-8", errors="replace") as f:
                    content = f.read()
                if old_str in content:
                    content = content.replace(old_str, new_str)
                    with open(filepath, "w", encoding="utf-8") as f:
                        f.write(content)
                    count += 1
            except Exception as e:
                print(f"Error processing {filepath}: {e}")

print(f"Reverted imports in {count} Kotlin/build files.")
