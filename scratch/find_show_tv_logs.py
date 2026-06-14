import os

scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
log_files = [os.path.join(scratch_dir, f) for f in os.listdir(scratch_dir) if f.endswith('.txt') or f.endswith('.log')]
search_terms = ["show", "tv", "webview", "direct", "import", "embed69", "showflix"]

for file in log_files:
    try:
        with open(file, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
            found = []
            for term in search_terms:
                if term in content.lower():
                    found.append(term)
            if found:
                print(f"File {os.path.basename(file)} matches terms: {found}")
                # Print lines containing any of the terms
                f.seek(0)
                lines = f.readlines()
                match_count = 0
                for line in lines:
                    if any(term in line.lower() for term in search_terms):
                        print(f"  {line.strip()[:150]}")
                        match_count += 1
                        if match_count > 10:
                            print("  ... truncated ...")
                            break
    except Exception as e:
        print(f"Error reading {file}: {e}")
