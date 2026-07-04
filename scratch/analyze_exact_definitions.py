import os
import re
import json

ROOT_DIR = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"

TARGET_DOMAINS = {
  "moviesdrive": "https://new4.moviesdrives.my",
  "HDHUB4u": "https://new2.hdhub4u.cl",
  "4khdhub": "https://4khdhub.one",
  "MultiMovies": "https://multimovies.makeup",
  "bollyflix": "https://new.bollyflix.med",
  "UHDMovies": "https://uhdmovies.food",
  "moviesmod": "https://moviesmod.army",
  "topMovies": "https://moviesleech.bar",
  "hdmovie2": "https://hdmo2.com",
  "vegamovies": "https://vegamovies.navy",
  "rogmovies": "https://rogmovies.cv",
  "luxmovies": "https://luxmovies1.shop",
  "movierulzhd": "https://123moviesfree9.cv",
  "extramovies": "https://extramovies.miami/cgi-sys/suspendedpage.cgi",
  "banglaplex": "https://banglaplex.lat",
  "toonstream": "https://toonstream.vip",
  "telugumv": "https://telugumv.net",
  "filmycab": "https://filmycab.co",
  "tellyhd": "https://tellyhd.im",
  "filmyfiy": "https://filmyfly.cafe",
  "hindmoviez": "https://hindmovie.icu",
  "tamilblasters": "https://www.1tamilblasters.pro",
  "hubcloud": "https://hubcloud.foo",
  "movienestbd": "https://movienestbd.pics",
  "movies4u": "https://new3.movies4u.finance",
  "cinevood": "https://www.google.com",
  "dudefilms": "https://dudefilms.living",
  "fibwatch": "https://fibwatch.art",
  "fibtoon": "https://fibtoon.top",
  "fibdrama": "https://fibdrama.top",
  "xprimehub": "https://xprimehub.bond",
  "m4ufree": "https://ww4.m4ufree.lat",
  "pencurimoviesubmalay": "https://ww105.pencurimoviesubmalay.guru",
  "zinkmovies": "https://new2.zinkmovies.wtf",
  "cinefreak": "https://cinefreak.nl"
}

# Normalize keys to lowercase for matching
normalized_targets = {k.lower(): (k, v) for k, v in TARGET_DOMAINS.items()}

def find_exact_definitions():
    found = []
    
    for root, dirs, files in os.walk(ROOT_DIR):
        if any(p in root for p in ["build", ".gradle", ".kotlin"]):
            continue
        for file in files:
            if not file.endswith(".kt"):
                continue
            path = os.path.join(root, file)
            try:
                with open(path, 'r', encoding='utf-8', errors='ignore') as f:
                    lines = f.readlines()
                
                for idx, line in enumerate(lines):
                    # Check for mainUrl definitions
                    if "mainUrl" in line:
                        # See if there's a hardcoded domain/URL or fallback
                        for norm_key, (orig_key, new_url) in normalized_targets.items():
                            if norm_key in line.lower() or any(term in line.lower() for term in [orig_key.lower()]):
                                found.append({
                                    "file": os.path.relpath(path, ROOT_DIR),
                                    "line": idx + 1,
                                    "type": "mainUrl",
                                    "content": line.strip(),
                                    "target": orig_key,
                                    "new_url": new_url
                                })
                                break
                    # Check for JsonProperty / getDomains model classes
                    elif "JsonProperty" in line:
                        for norm_key, (orig_key, new_url) in normalized_targets.items():
                            if f'"{norm_key}"' in line.lower() or f'"{orig_key.lower()}"' in line.lower():
                                found.append({
                                    "file": os.path.relpath(path, ROOT_DIR),
                                    "line": idx + 1,
                                    "type": "JsonProperty",
                                    "content": line.strip(),
                                    "target": orig_key,
                                    "new_url": new_url
                                })
                                break
            except Exception:
                pass
                
    # Format and save results
    out_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\exact_definitions.json"
    with open(out_path, 'w', encoding='utf-8') as f:
        json.dump(found, f, indent=2)
    print(f"Saved {len(found)} definitions to {out_path}")

if __name__ == "__main__":
    find_exact_definitions()
