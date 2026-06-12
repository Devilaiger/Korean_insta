import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\captured_live_logs.txt"
    try:
        with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    print(f"Searching for search terms in {len(lines)} lines...")
    
    keywords = ["search", "query", "hlowb", "castletvsearch", "searchbykeyword", "providersactive"]
    matches = []
    for i, line in enumerate(lines):
        for kw in keywords:
            if kw in line.lower():
                matches.append((i+1, line.strip()))
                break
                
    print(f"Found {len(matches)} matches:")
    for idx, line in matches[:100]:
        print(f"{idx}: {line.encode('ascii', errors='replace').decode('ascii')}")
    if len(matches) > 100:
        print(f"... and {len(matches) - 100} more matches ...")

if __name__ == "__main__":
    main()
