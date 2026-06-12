import os
import re

def main():
    root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
    fields = [
        "ANICHI_API", "ANICHI_APP", "ANICHI_ENDPOINT", "ANICHI_SERVER",
        "CC_COOKIE", "FanCode_API", "JapanIPTV", "KissKh", "KisskhSub",
        "NuvFeb", "PirateIPTV", "SIMKL_CLIENT_ID", "SUPERSTREAM_FOURTH_API",
        "SUPERSTREAM_THIRD_API", "SonyIPTV", "Su_sports", "SuperToken",
        "TMDB_API", "TMDB_KEY", "YFXDEC", "YFXENC", "ZSHOW_API"
    ]
    
    for field in fields:
        print(f"=== Usage of {field} ===")
        found = False
        pattern = re.compile(rf'\bBuildConfig\.{field}\b')
        for dirpath, dirnames, filenames in os.walk(root):
            for filename in filenames:
                if filename.endswith('.kt') or filename.endswith('.java'):
                    filepath = os.path.join(dirpath, filename)
                    try:
                        with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                            for idx, line in enumerate(f, 1):
                                if pattern.search(line):
                                    rel_path = os.path.relpath(filepath, root)
                                    print(f"  {rel_path}:{idx}: {line.strip()}")
                                    found = True
                    except Exception:
                        pass
        if not found:
            print("  Not found in source files (might be imported/static).")

if __name__ == "__main__":
    main()
