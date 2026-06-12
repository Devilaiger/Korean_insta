import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\app_logcat.txt"
    try:
        content = None
        for enc in ['utf-8', 'utf-16', 'utf-16-le', 'utf-16-be', 'latin-1']:
            try:
                with open(logpath, 'r', encoding=enc) as f:
                    content = f.read()
                print(f"Read successfully with encoding: {enc}")
                break
            except Exception:
                continue
        if content is None:
            with open(logpath, 'rb') as f:
                raw = f.read()
            content = raw.decode('utf-8', errors='ignore')
            print("Fallback to binary read with ignore")
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    print(f"Total lines: {len(lines)}")

    interesting_patterns = [
        re.compile(r"Castle", re.IGNORECASE),
        re.compile(r"cncverse", re.IGNORECASE),
        re.compile(r"Exception", re.IGNORECASE),
    ]

    matched = []
    for i, line in enumerate(lines):
        for pat in interesting_patterns:
            if pat.search(line):
                matched.append((i+1, line.strip()))
                break

    print(f"Total matched lines: {len(matched)}")
    for idx, line in matched[:100]:
        safe_line = line.encode('ascii', errors='replace').decode('ascii')
        print(f"{idx}: {safe_line}")
    if len(matched) > 100:
        print(f"... and {len(matched) - 100} more matches ...")

if __name__ == "__main__":
    main()
