import os

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\app_logcat.txt"
    if not os.path.exists(logpath):
        print("Log file not found.")
        return
        
    print(f"Reading {logpath}...")
    with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
        lines = f.readlines()
        
    print(f"Total lines: {len(lines)}")
    
    # Let's find matches where "loadLinks" or "Exception" or "Error" or "NoSuchMethod" is present
    # AND either "22255" or "System.err" is present.
    matches = []
    for idx, line in enumerate(lines):
        if "loadLinks" in line or "Exception" in line or "NoSuchMethod" in line or "No virtual method" in line or "ClassCastException" in line:
            matches.append(idx)
            
    print(f"Found {len(matches)} matching lines. Printing context of each:")
    
    # We will print the surrounding context for each match, merging overlapping ranges
    printed_indices = set()
    for m in matches:
        start = max(0, m - 5)
        end = min(len(lines), m + 15)
        
        # Check if already printed
        if start in printed_indices and end - 1 in printed_indices:
            continue
            
        print(f"\n--- Context around line {m+1} ---")
        for k in range(start, end):
            print(f"L{k+1}: {lines[k].strip()}")
            printed_indices.add(k)
        print("-" * 50)

if __name__ == "__main__":
    main()
