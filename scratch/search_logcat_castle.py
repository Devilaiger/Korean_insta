with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\app_logcat.txt", "r", encoding="utf-8", errors="ignore") as f:
    lines = f.readlines()

for i, line in enumerate(lines):
    if "castletv" in line.lower() or "cncverse" in line.lower():
        # Print the line and 3 lines before/after
        print(f"--- Match at line {i+1} ---")
        start = max(0, i - 3)
        end = min(len(lines), i + 4)
        for j in range(start, end):
            prefix = "-> " if j == i else "   "
            print(f"{j+1:5d}{prefix}{lines[j].strip()}")
