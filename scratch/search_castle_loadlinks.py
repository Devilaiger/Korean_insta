import os
import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass
        
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt") or f.endswith(".log")]
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
        except Exception:
            continue
            
        if "castletv" in content.lower():
            lines = content.splitlines()
            for idx, line in enumerate(lines):
                # Search for exceptions or failures around CastleTvProvider
                if "castletv" in line.lower() and ("exception" in line.lower() or "error" in line.lower() or "caused by" in line.lower() or "at " in line.lower()):
                    print(f"=== Found in {filename} at line {idx+1} ===")
                    start = max(0, idx - 5)
                    end = min(len(lines), idx + 20)
                    for j in range(start, end):
                        try:
                            print(f"  {j+1}: {lines[j]}")
                        except Exception:
                            print(f"  {j+1}: <unicode error>")
                    print("-" * 60)

if __name__ == "__main__":
    main()
