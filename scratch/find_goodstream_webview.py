filepath = r"app\src\main\java\com\seoulentertainment\app\ui\player\SeoulEntertainmentIPlayer.kt"
with open(filepath, 'r', encoding='utf-8') as f:
    lines = f.readlines()

for idx, line in enumerate(lines):
    if "goodstream" in line.lower() or "webview" in line.lower():
        safe_line = line.strip().encode('ascii', errors='replace').decode('ascii')
        print(f"{idx+1}: {safe_line}")
