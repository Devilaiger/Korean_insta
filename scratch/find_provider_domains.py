import os
import re
import json

# Reconfigure stdout to use UTF-8
import sys
sys.stdout.reconfigure(encoding='utf-8')

ROOT_DIR = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"

TARGET_KEYS = [
    "moviesdrive", "hdhub4u", "4khdhub", "multimovies", "bollyflix",
    "uhdmovies", "moviesmod", "topmovies", "hdmovie2", "vegamovies",
    "rogmovies", "luxmovies", "movierulzhd", "extramovies", "banglaplex",
    "toonstream", "telugumv", "filmycab", "tellyhd", "filmyfiy", "filmyfly",
    "hindmoviez", "tamilblasters", "hubcloud", "movienestbd", "movies4u",
    "cinevood", "dudefilms", "fibwatch", "fibtoon", "fibdrama", "xprimehub",
    "m4ufree", "pencurimoviesubmalay", "pencurimovie", "zinkmovies", "cinefreak"
]

def find_matches():
    results = {}
    for key in TARGET_KEYS:
        results[key] = []
        
    for root, dirs, files in os.walk(ROOT_DIR):
        # Skip build and intermediate folders
        if "build" in root or ".gradle" in root or ".kotlin" in root:
            continue
            
        for file in files:
            if not (file.endswith(".kt") or file.endswith(".properties") or file.endswith(".json")):
                continue
                
            file_path = os.path.join(root, file)
            try:
                with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
                    content = f.read()
                    
                for key in TARGET_KEYS:
                    # Search for key or variations (e.g. with domain markers)
                    # We can look for patterns like mainUrl = ..., or @param:JsonProperty("key"), or val key: String
                    matches = re.finditer(r'(mainUrl\s*=.*?|getDomains\(\)|JsonProperty\("' + key + r'"\)|val\s+' + key + r'\b|' + key + r'API\b)', content, re.IGNORECASE)
                    for m in matches:
                        line_no = content.count('\n', 0, m.start()) + 1
                        line_content = content.split('\n')[line_no - 1]
                        results[key].append({
                            "file": os.path.relpath(file_path, ROOT_DIR),
                            "line": line_no,
                            "match": line_content.strip()
                        })
            except Exception as e:
                pass
                
    # Format and print results
    print(json.dumps(results, indent=2))

if __name__ == "__main__":
    find_matches()
