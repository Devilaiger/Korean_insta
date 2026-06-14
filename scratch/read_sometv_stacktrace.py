with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\pid_8502_logcat.txt", "r", encoding="utf-8", errors="ignore") as f:
    lines = f.readlines()
    for idx in range(3185, min(3235, len(lines))):
        print(f"Line {idx+1}: {lines[idx].strip()}")
