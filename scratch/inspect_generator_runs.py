import os

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    hashes = ["99fdf8e", "b3031bf", "ea85945", "ca326e3"]
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except Exception:
            continue
            
        found = False
        for idx, line in enumerate(lines):
            if any(h in line for h in hashes) and "loadLinks" in line:
                found = True
                print(f"\n==================================================")
                print(f"Found generator log in {filename} at line {idx+1}:")
                # Print 10 lines before and 60 lines after
                start = max(0, idx - 10)
                end = min(len(lines), idx + 80)
                for k in range(start, end):
                    print(f"L{k+1}: {lines[k].strip()}")
                    
        if found:
            print("==================================================")

if __name__ == "__main__":
    main()
