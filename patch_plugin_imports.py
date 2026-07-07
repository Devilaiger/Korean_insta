import os

plugins_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
old_str = "com.lagradost.cloudstream3"
new_str = "com.seoulentertainment.app"

count = 0
for root, dirs, files in os.walk(plugins_dir):
    if "SomeTVProvider" in root or "KatMovieHDProvider" in root:
        continue
    for file in files:
        if file.endswith(".kt"):
            filepath = os.path.join(root, file)
            try:
                # Open with errors='ignore' or 'replace' to prevent codec crash
                with open(filepath, "r", encoding="utf-8", errors="replace") as f:
                    content = f.read()
                if old_str in content:
                    content = content.replace(old_str, new_str)
                    content = content.replace("com.seoulentertainment.app.plugins", "com.lagradost.cloudstream3.plugins")
                    with open(filepath, "w", encoding="utf-8") as f:
                        f.write(content)
                    count += 1
            except Exception as e:
                print(f"Error processing {filepath}: {e}")

print(f"Updated imports in {count} Kotlin files.")
