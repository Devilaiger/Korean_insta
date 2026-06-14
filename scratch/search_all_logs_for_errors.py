import os

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt") or f.endswith(".log")]
    print(f"Scanning {len(files)} log files...")
    
    keywords = ["cncverse", "castle", "compattypes", "nosuchmethod", "classcast"]
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
        except Exception:
            continue
            
        if any(kw in content.lower() for kw in keywords):
            print(f"\n=================== Found matches in {filename} ===================")
            lines = content.splitlines()
            match_indices = []
            for idx, line in enumerate(lines):
                if any(kw in line.lower() for kw in keywords) and ("exception" in line.lower() or "error" in line.lower() or "at " in line.lower() or "caused by" in line.lower()):
                    match_indices.append(idx)
            
            print(f"Found {len(match_indices)} matching lines in {filename}.")
            # Print the last 3 matches to see the most recent ones
            for idx in match_indices[-3:]:
                print(f"--- Match at line {idx+1} ---")
                start = max(0, idx - 5)
                end = min(len(lines), idx + 20)
                for j in range(start, end):
                    print(f"  {j+1}: {lines[j]}")
                print("-" * 50)

if __name__ == "__main__":
    main()
