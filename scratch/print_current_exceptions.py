import os

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt"
    if not os.path.exists(logpath):
        print("Log file not found.")
        return
        
    print(f"Reading {logpath}...")
    with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
        lines = f.readlines()
        
    print(f"Total lines: {len(lines)}")
    
    # We want to identify any exception trace. Typically, standard stack traces have:
    # "System.err" or "AndroidRuntime" or "Exception" or "\tat com."
    # Let's print chunks containing these.
    i = 0
    while i < len(lines):
        line = lines[i]
        if "System.err" in line or "AndroidRuntime" in line or "Exception" in line or "at com.seoul" in line or "at com.lagradost" in line or "at com.cncverse" in line:
            # Print a window around this
            start = max(0, i - 2)
            end = min(len(lines), i + 20)
            print(f"\n--- Exception context at line {i+1} ---")
            for j in range(start, end):
                print(f"  {j+1}: {lines[j].strip()}")
            print("-" * 50)
            i = end # skip ahead to avoid overlapping prints
        else:
            i += 1

if __name__ == "__main__":
    main()
