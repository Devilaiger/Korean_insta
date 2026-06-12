import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\full_logcat.txt"
    try:
        with open(logpath, "r", encoding="utf-8", errors="ignore") as f:
            lines = f.readlines()
    except Exception as e:
        print(f"Error reading {logpath}: {e}")
        return

    print(f"Total lines in full logcat: {len(lines)}")

    interesting_patterns = [
        re.compile(r"16040"),
        re.compile(r"Castle", re.IGNORECASE),
        re.compile(r"cncverse", re.IGNORECASE),
        re.compile(r"com.seoulentertainment", re.IGNORECASE),
    ]

    matched_lines = []
    for i, line in enumerate(lines):
        for pattern in interesting_patterns:
            if pattern.search(line):
                matched_lines.append((i+1, line.strip()))
                break

    print(f"Total matched lines: {len(matched_lines)}")
    # Print the last 100 matched lines
    for idx, line in matched_lines[-100:]:
        print(f"{idx}: {line}")

if __name__ == "__main__":
    main()
