import os
import re

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt") or f.endswith(".log")]
    
    found_any = False
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
        except Exception:
            continue
            
        if "hdrezka" in content.lower():
            # Find lines containing hdrezka and look for errors/exceptions nearby
            lines = content.splitlines()
            for idx, line in enumerate(lines):
                if "hdrezka" in line.lower() and ("error" in line.lower() or "exception" in line.lower() or "fail" in line.lower() or "at " in line.lower() or "caused by" in line.lower()):
                    print(f"--- Found in {filename} at line {idx+1} ---")
                    start = max(0, idx - 5)
                    end = min(len(lines), idx + 15)
                    for j in range(start, end):
                        print(f"  {j+1}: {lines[j]}")
                    print("-" * 50)
                    found_any = True
                    
    if not found_any:
        print("No hdrezka error logs found.")

if __name__ == "__main__":
    main()
