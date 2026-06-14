import os

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    phrases = ["NoSuchMethodError", "ClassCastException", "No virtual method", "NullPointerException", "IllegalArgumentException", "loadLinks with generator="]
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except Exception:
            continue
            
        matches = []
        for idx, line in enumerate(lines):
            if any(p in line for p in phrases):
                matches.append(idx)
                
        if matches:
            print(f"=== Found {len(matches)} matches in {filename} ===")
            printed_indices = set()
            for m in matches:
                start = max(0, m - 5)
                end = min(len(lines), m + 20)
                if start in printed_indices and end - 1 in printed_indices:
                    continue
                print(f"--- {filename} L{m+1} ---")
                for k in range(start, end):
                    print(f"  L{k+1}: {lines[k].strip()}")
                    printed_indices.add(k)
                print("-" * 50)

if __name__ == "__main__":
    main()
