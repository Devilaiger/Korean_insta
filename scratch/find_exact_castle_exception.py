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
        if "CastleTvProvider" in content:
            print(f"\n--- Found in {filename} ---")
            lines = content.splitlines()
            count = 0
            for idx, line in enumerate(lines):
                if "CastleTvProvider" in line and ("exception" in line.lower() or "error" in line.lower() or "at " in line.lower()):
                    # Print 5 lines before and 25 lines after
                    start = max(0, idx - 5)
                    end = min(len(lines), idx + 25)
                    print(f"Lines {start+1}-{end}:")
                    for j in range(start, end):
                        # print safely
                        try:
                            print(f"  {j+1}: {lines[j]}")
                        except Exception:
                            print(f"  {j+1}: <unicode print error>")
                    print("-" * 40)
                    count += 1
                    if count >= 3: # Limit matches per file
                        break

if __name__ == "__main__":
    main()
