import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt"
    try:
        with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    print(f"Total lines: {len(lines)}")

    # Search for lines containing "search" (case-insensitive) but exclude things like UI layout or package manager unless relevant.
    # We want to see logs from providers or SearchViewModel.
    matched = []
    for i, line in enumerate(lines):
        if "search" in line.lower() or "query" in line.lower():
            # Filter out some very common android framework search logs if they are too noisy
            if "searchManager" in line or "searchbar" in line.lower() or "SearchHistory" in line:
                continue
            matched.append((i+1, line.strip()))

    print(f"Matched lines ({len(matched)}):")
    for idx, line in matched[:100]:
        print(f"{idx}: {line}")
    if len(matched) > 100:
        print(f"... and {len(matched) - 100} more ...")

if __name__ == "__main__":
    main()
