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
        if "com.cncverse" in content:
            lines = content.splitlines()
            for idx, line in enumerate(lines):
                # We want to find any line that contains com.cncverse.CastleTvProvider.loadLinks or has an exception within 10 lines of CastleTvProvider
                if "CastleTvProvider.loadLinks" in line or "CastleTvProvider" in line and ("exception" in line.lower() or "error" in line.lower() or "caused by" in line.lower() or "at " in line.lower()):
                    start = max(0, idx - 10)
                    end = min(len(lines), idx + 25)
                    print(f"=== Match in {filename} at line {idx+1} ===")
                    for j in range(start, end):
                        print(f"  {j+1}: {lines[j]}")
                    print("-" * 50)
                    # Let's print a few matches
                    # But don't print too many
                    # Continue searching to see if there are other different exceptions

if __name__ == "__main__":
    main()
