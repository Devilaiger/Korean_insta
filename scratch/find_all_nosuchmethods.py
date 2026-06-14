import os
import re

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    unique_errors = set()
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
        except Exception:
            continue
            
        # find NoSuchMethodError or No virtual method
        matches = re.findall(r"(NoSuchMethodError:.*|No virtual method.*)", content)
        for m in matches:
            unique_errors.add(m.strip())
            
    print(f"Found {len(unique_errors)} unique errors:")
    for err in sorted(unique_errors):
        print(f" - {err}")

if __name__ == "__main__":
    main()
