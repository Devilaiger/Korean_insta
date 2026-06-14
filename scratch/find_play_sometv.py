import os

scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
log_files = [os.path.join(scratch_dir, f) for f in os.listdir(scratch_dir) if f.endswith('.txt') or f.endswith('.log')]
search_terms = ["sometv", "goodstream"]

for file in log_files:
    try:
        with open(file, 'r', encoding='utf-8', errors='ignore') as f:
            lines = f.readlines()
            printed = 0
            for idx, line in enumerate(lines):
                if any(term in line.lower() for term in search_terms):
                    if printed == 0:
                        print(f"File {os.path.basename(file)} contains matches:")
                    print(f"  Line {idx+1}: {line.strip()[:200]}")
                    printed += 1
                    if printed > 30:
                        print("  ... truncated ...")
                        break
    except Exception as e:
        print(f"Error reading {file}: {e}")
