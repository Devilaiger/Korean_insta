import os

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except Exception:
            continue
            
        for i, line in enumerate(lines):
            if "loadLinks" in line and "Exception" in line or "ClassCastException" in line or "at com.cncverse" in line:
                print(f"Found match in {filename} at line {i+1}:")
                start = max(0, i - 5)
                end = min(len(lines), i + 15)
                for k in range(start, end):
                    print(f"  {k+1}: {lines[k].strip()}")
                print("-" * 50)

if __name__ == "__main__":
    main()
