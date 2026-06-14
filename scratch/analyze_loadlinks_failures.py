import os
import re

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
        except Exception:
            continue
            
        print(f"Searching in {filename}...")
        # Find occurrences of loadLinks and print the next 20 lines
        matches = [m.start() for m in re.finditer(r"loadLinks", content)]
        if not matches:
            continue
            
        print(f"  Found {len(matches)} occurrences of loadLinks in {filename}:")
        count = 0
        for pos in matches:
            # Get surrounding text
            start = max(0, pos - 100)
            end = min(len(content), pos + 1000)
            chunk = content[start:end]
            print(f"--- Match {count+1} in {filename} (pos {pos}) ---")
            print(chunk)
            print("="*60)
            count += 1
            if count >= 3:
                break

if __name__ == "__main__":
    main()
