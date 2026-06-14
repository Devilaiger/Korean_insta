import os

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\captured_live_logs.txt"
    if not os.path.exists(logpath):
        print("Log file not found.")
        return
        
    print(f"Reading {logpath}...")
    with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
        
    # Find all occurrences of CastleTvProvider.load
    import re
    matches = [m.start() for m in re.finditer(r"CastleTvProvider\.load", content)]
    print(f"Found {len(matches)} matches for CastleTvProvider.load")
    
    for idx, pos in enumerate(matches):
        start = max(0, pos - 500)
        end = min(len(content), pos + 2500)
        chunk = content[start:end]
        print(f"\n=================== Match {idx+1} ===================")
        print(chunk)
        print("="*60)

if __name__ == "__main__":
    main()
