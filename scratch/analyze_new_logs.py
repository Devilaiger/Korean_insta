import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\pid_23177_logcat_new.txt"
    try:
        with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    print(f"Total lines: {len(lines)}")

    interesting_patterns = [
        re.compile(r"CastleTvSearch", re.IGNORECASE),
        re.compile(r"Castle", re.IGNORECASE),
    ]

    matched = []
    for i, line in enumerate(lines):
        for pat in interesting_patterns:
            if pat.search(line):
                matched.append((i+1, line.strip()))
                break

    print(f"Total matched lines: {len(matched)}")
    for idx, line in matched[-100:]:
        safe_line = line.encode('ascii', errors='replace').decode('ascii')
        print(f"{idx}: {safe_line}")

if __name__ == "__main__":
    main()
