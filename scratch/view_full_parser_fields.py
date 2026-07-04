import os
import re

ROOT_DIR = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"

files_to_check = [
    r"Ultima\src\main\kotlin\com\phisher98\Utils\UltimaUtils.kt",
    r"StreamPlay\src\main\kotlin\com\Phisher98\StreamPlayParser.kt"
]

for rel_path in files_to_check:
    full_path = os.path.join(ROOT_DIR, rel_path)
    if not os.path.exists(full_path):
        print(f"NOT FOUND: {rel_path}")
        continue
    try:
        with open(full_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        match = re.search(r'(data class DomainsParser|class DomainsParser)', content)
        if match:
            start_idx = match.start()
            line_no = content.count('\n', 0, start_idx) + 1
            print(f"=== {rel_path} ===")
            lines_content = content.split('\n')[line_no-1 : line_no+55]
            print('\n'.join(lines_content))
            print()
    except Exception as e:
        print(f"ERROR reading {rel_path}: {e}")
