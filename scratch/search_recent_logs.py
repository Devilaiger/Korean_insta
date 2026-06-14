import os

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt"
    if not os.path.exists(logpath):
        print("Log file not found.")
        return
        
    print(f"Reading {logpath}...")
    with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()
        
    lines = content.splitlines()
    print(f"Total lines: {len(lines)}")
    
    # Let's search for stack traces (lines with "at " or "Exception" or "Error") containing cncverse or lagradost
    # We will print the surrounding context of the first 5 matches.
    count = 0
    for i, line in enumerate(lines):
        if ("cncverse" in line.lower() or "castle" in line.lower() or "compattypes" in line.lower() or "nosuchmethod" in line.lower() or "classcast" in line.lower()) and ("exception" in line.lower() or "error" in line.lower() or "at " in line.lower() or "caused by" in line.lower()):
            print(f"\n--- Match {count+1} at line {i+1} ---")
            start = max(0, i - 10)
            end = min(len(lines), i + 30)
            for j in range(start, end):
                print(f"  {j+1}: {lines[j]}")
            print("-" * 50)
            count += 1
            if count >= 10:
                break

if __name__ == "__main__":
    main()
