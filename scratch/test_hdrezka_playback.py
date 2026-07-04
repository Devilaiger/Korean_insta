from curl_cffi import requests
import sys
import re
import json
import base64
import time

# Reconfigure stdout/stderr to use UTF-8
sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

def get_trash(arr, item):
    import itertools
    trash = []
    for p in itertools.product(arr, repeat=item):
        trash.append("".join(p))
    return trash

def decrypt_stream_url(data):
    if data.startswith("["):
        return data
        
    trash_list = ["@", "#", "!", "^", "$"]
    trash_set = get_trash(trash_list, 2) + get_trash(trash_list, 3)
    
    trash_string = data.replace("#h", "").replace("//_//", "")
    
    # Sort trash_set by length descending to replace larger ones first
    trash_set.sort(key=len, reverse=True)
    
    for it in trash_set:
        temp = base64.b64encode(it.encode('utf-8')).decode('utf-8')
        trash_string = trash_string.replace(temp, "")
        
    # Standard base64 decoding helper
    missing_padding = len(trash_string) % 4
    if missing_padding:
        trash_string += '=' * (4 - missing_padding)
    return base64.b64decode(trash_string).decode('utf-8', errors='ignore')

def main():
    print("=== STARTING HDREZKA PLAYBACK EXTRACTION ===")
    
    # 1. Prepare session using curl_cffi
    session = requests.Session()

    
    url = "https://rezka.ag/series/melodrama/90031-stoykiy-doktor-2026.html"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Referer": "https://rezka.ag/"
    }
    
    print(f"Fetching page: {url}")
    try:
        r = session.get(url, headers=headers, impersonate="chrome", timeout=15)
        print("Page status code:", r.status_code)
        if r.status_code != 200:
            print("Failed to load page.")
            return
            
        html = r.text
        # Extract ID
        id_match = re.search(r'/(\d+)-[^/]+\.html$', url)
        film_id = id_match.group(1) if id_match else url.split("/")[-1].split("-")[0]
        print(f"Film/Series ID: {film_id}")
        
        # Extract translator/favs/init CDN info
        favs_match = re.search(r'id="ctrl_favs"\s+value="(\d+)"', html)
        favs = favs_match.group(1) if favs_match else ""
        print(f"Favs: {favs}")
        
        # Find all script tags containing translation/CDN events
        translators = []
        # translators list is usually in ul#translators-list li
        trans_matches = re.findall(r'<li[^>]*data-translator_id="(\d+)"[^>]*>([^<]+)</li>', html)
        for t_id, t_name in trans_matches:
            translators.append({"name": t_name.strip(), "id": t_id})
            
        if not translators:
            # Fallback to search script for default translator
            match = re.search(r'initCDNSeriesEvents\(\d+,\s*(\d+)', html)
            if match:
                translators.append({"name": "HDrezka", "id": match.group(1)})
                
        print(f"Found translators: {translators}")
        
        # We need a season and episode to test series
        # Let's extract simple-episodes-tabs if available
        season = "1"
        episode = "1"
        ep_match = re.search(r'data-season_id="(\d+)"\s+data-episode_id="(\d+)"', html)
        if ep_match:
            season = ep_match.group(1)
            episode = ep_match.group(2)
        print(f"Testing Season {season}, Episode {episode}")
        
        if translators:
            translator_id = translators[0]["id"]
            translator_name = translators[0]["name"]
            
            # Post request to get cdn links
            cdn_url = f"https://rezka.ag/ajax/get_cdn_series/?t={int(time.time() * 1000)}"
            post_data = {
                "id": film_id,
                "translator_id": translator_id,
                "favs": favs,
                "season": season,
                "episode": episode,
                "action": "get_stream"
            }
            
            print(f"\nPosting to CDN API: {cdn_url}")
            print(f"Post data: {post_data}")
            
            # Important: referer must be set to the film URL
            r_cdn = session.post(cdn_url, headers=headers, data=post_data, impersonate="chrome", timeout=15)
            print("CDN API Status:", r_cdn.status_code)
            cdn_json = r_cdn.json()
            
            print("CDN API Encrypted URL response:", cdn_json.get("url")[:100] + "...")
            
            # Decrypt URL
            decrypted = decrypt_stream_url(cdn_json.get("url"))
            print(f"\nDecrypted Streams:\n{decrypted}")
            
            # Parse links
            # Links format: [360p]https://... or [720p]https://... or [1080p]https://...
            links_list = decrypted.split(",")
            for link_item in links_list:
                qual_match = re.search(r'^\[(.*?)\](.*)$', link_item.strip())
                if qual_match:
                    q = qual_match.group(1)
                    urls = qual_match.group(2).split(" or ")
                    print(f"\n🎉 HDRezka Playback Link ({q}):")
                    for u in urls:
                        print(f"  - {u}")
                        # Fetch the m3u8 header to verify it works
                        if ".m3u8" in u:
                            verify_headers = {
                                "User-Agent": headers["User-Agent"],
                                "Referer": "https://rezka.ag/",
                                "Origin": "https://rezka.ag"
                            }
                            try:
                                r_verify = session.get(u, headers=verify_headers, impersonate="chrome", timeout=10)
                                print(f"    [Verified] Response Status: {r_verify.status_code}")
                            except Exception as ve:
                                print(f"    [Verify Failed]: {ve}")
                                
        else:
            print("No translators found, cannot get CDN series streams.")
            
    except Exception as e:
        print("Error occurred:", e)

if __name__ == "__main__":
    main()
