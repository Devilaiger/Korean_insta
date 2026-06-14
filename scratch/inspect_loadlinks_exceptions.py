import os

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    # We want to find exceptions or class cast errors happening inside loadLinks or generateLinks or RepoLinkGenerator
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except Exception:
            continue
            
        matches = []
        for idx, line in enumerate(lines):
            # Check if line contains a class/method from loadLinks or RepoLinkGenerator and also an exception
            # Or if it contains a stacktrace from a provider.
            if ("loadLinks" in line or "RepoLinkGenerator" in line or "generateLinks" in line) and ("Exception" in line or "Error" in line or "NullPointerException" in line or "ClassCastException" in line or "NoSuchMethodError" in line):
                matches.append(idx)
            # Also capture any stacktrace lines of com.cncverse or other providers
            elif "com.cncverse" in line and ("Exception" in line or "Error" in line or "NoSuchMethodError" in line or "ClassCastException" in line):
                matches.append(idx)
                
        if matches:
            print(f"\n==========================================")
            print(f"Found {len(matches)} loadLinks errors in {filename}:")
            printed = set()
            for m in matches:
                start = max(0, m - 3)
                end = min(len(lines), m + 15)
                if start in printed and end-1 in printed:
                    continue
                print(f"--- L{m+1} ---")
                for k in range(start, end):
                    print(f"  {lines[k].strip()}")
                    printed.add(k)
            print("==========================================")

if __name__ == "__main__":
    main()
