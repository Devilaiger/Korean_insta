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
    print(f"Analyzing {len(lines)} lines...")
    
    # We want to find any line that has CastleTvProvider, com.cncverse, or any ClassCastException or crash related to plugins
    matched = []
    for i, line in enumerate(lines):
        if "com.cncverse" in line or "CastleTv" in line or "classcast" in line.lower() or "exception" in line.lower() or "failed to load" in line.lower():
            matched.append((i+1, line.strip()))
            
    print(f"Found {len(matched)} matching lines:")
    for idx, line in matched[:150]:
        print(f"{idx}: {line.encode('ascii', errors='replace').decode('ascii')}")
    if len(matched) > 150:
        print(f"... and {len(matched) - 150} more matches ...")

if __name__ == "__main__":
    main()
