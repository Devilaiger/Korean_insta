import os
import re

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    interesting_patterns = [
        re.compile(r"CastleTvProvider", re.IGNORECASE),
        re.compile(r"com.cncverse", re.IGNORECASE),
        re.compile(r"CastleTv", re.IGNORECASE)
    ]
    
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except Exception as e:
            continue
            
        print(f"Searching in {filename} ({len(lines)} lines)...")
        matches = []
        for i, line in enumerate(lines):
            for pattern in interesting_patterns:
                if pattern.search(line):
                    matches.append((i+1, line.strip()))
                    break
        if matches:
            print(f"  Found {len(matches)} matches in {filename}:")
            # Print up to 10 matches
            for idx, line in matches[:10]:
                print(f"    {idx}: {line[:150]}")
            if len(matches) > 10:
                # Also search if there is a stack trace containing "Exception" or "Error" or "at " in the next 10 lines
                print(f"    ... and {len(matches) - 10} more matches")
                
            # Specifically check for exception traces matching our lines
            for idx, line in matches:
                if "Exception" in line or "Error" in line or "at com.cncverse" in line or "W  \tat " in line:
                    print(f"    [Trace] {idx}: {line}")
                    # print 3 lines after
                    start = idx
                    end = min(idx + 10, len(lines))
                    for k in range(start, end):
                        print(f"            {k+1}: {lines[k].strip()}")
                    print("-" * 40)

if __name__ == "__main__":
    main()
