import os
import re

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    unique_exceptions = set()
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except Exception:
            continue
            
        print(f"Analyzing {filename}...")
        for i, line in enumerate(lines):
            if any(word in line for word in ["ClassCastException", "NoSuchMethodError", "AbstractMethodError", "No virtual method"]):
                unique_exceptions.add(line.strip())
                # Print context
                print(f"Match in {filename} at line {i+1}:")
                start = max(0, i - 2)
                end = min(len(lines), i + 10)
                for k in range(start, end):
                    print(f"  {k+1}: {lines[k].strip()}")
                print("-" * 50)
            
    print(f"\nFound {len(unique_exceptions)} unique exceptions/errors:")
    for exc in sorted(list(unique_exceptions))[:100]:
        print(f" - {exc}")

if __name__ == "__main__":
    main()
