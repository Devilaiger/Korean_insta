import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\full_logcat_latest.txt"
    try:
        with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    print(f"Analyzing {len(lines)} lines from latest full logcat...")

    interesting_patterns = [
        re.compile(r"Castle", re.IGNORECASE),
        re.compile(r"cncverse", re.IGNORECASE),
        re.compile(r"CastleTvSearch", re.IGNORECASE),
    ]

    matched = []
    for i, line in enumerate(lines):
        # We also check for PID 24774 in the line
        is_pid = "24774" in line
        has_pattern = any(pat.search(line) for pat in interesting_patterns)
        if has_pattern or (is_pid and ("exception" in line.lower() or "error" in line.lower() or "fail" in line.lower() or "search" in line.lower())):
            matched.append((i+1, line.strip()))

    print(f"Total matched lines: {len(matched)}")
    for idx, line in matched[-100:]:
        safe_line = line.encode('ascii', errors='replace').decode('ascii')
        print(f"{idx}: {safe_line}")

if __name__ == "__main__":
    main()
