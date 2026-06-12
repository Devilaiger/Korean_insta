import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\pid_24774_logcat.txt"
    try:
        with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    print(f"Searching for CastleTvSearch in {len(lines)} lines...")
    
    matches = []
    for i, line in enumerate(lines):
        if "CastleTvSearch" in line:
            matches.append((i+1, line.strip()))
            
    print(f"Found {len(matches)} matches:")
    for idx, line in matches:
        print(f"{idx}: {line.encode('ascii', errors='replace').decode('ascii')}")

if __name__ == "__main__":
    main()
