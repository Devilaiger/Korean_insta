import os

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt") or f.endswith(".log")]
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
        except Exception:
            continue
        if "CastleTvProvider.kt" in content or "com.cncverse" in content:
            print(f"=== Found in {filename} ===")
            lines = content.splitlines()
            for idx, line in enumerate(lines):
                if "com.cncverse" in line or "CastleTvProvider.kt" in line:
                    # Print 10 lines before and 10 lines after to find exception
                    start = max(0, idx - 10)
                    end = min(len(lines), idx + 15)
                    print(f"Match at line {idx+1}:")
                    for j in range(start, end):
                        print(f"  {j+1}: {lines[j]}")
                    print("-" * 50)
                    break # Limit to one match per file for brevity

if __name__ == "__main__":
    main()
