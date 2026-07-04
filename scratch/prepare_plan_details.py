import json
import os

DEFINITIONS_PATH = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\exact_definitions.json"

with open(DEFINITIONS_PATH, 'r', encoding='utf-8') as f:
    definitions = json.load(f)

# Group by file
files_map = {}
for d in definitions:
    fpath = d["file"]
    if fpath not in files_map:
        files_map[fpath] = []
    files_map[fpath].append(d)

print("Files to modify:")
for fpath, items in files_map.items():
    print(f"\n- {fpath}:")
    for item in items:
        print(f"  Line {item['line']}: {item['content']} -> target: {item['target']} ({item['new_url']})")
