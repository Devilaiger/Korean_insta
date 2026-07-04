import requests
import sys
import json

# Reconfigure stdout/stderr to use UTF-8
sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Accept": "application/json"
}

BASE_URL = "https://kisskh.nl"

# Local properties values for decryption scripts
KISSKH_DECRYPT_API = "https://script.google.com/macros/s/AKfycbzn8B31PuDxzaMa9_CQ0VGEDasFqfzI5bXvjaIZH4DM8DNq9q6xj1ALvZNz_JT3jF0suA/exec?id="

def main():
    print("=== STARTING KISSKH亚洲剧集流媒体测试 ===")
    
    query = "bloodhounds"
    search_url = f"{BASE_URL}/api/DramaList/Search?q={query}&type=0"
    print(f"Searching: {search_url}")
    
    try:
        r = requests.get(search_url, headers=HEADERS, timeout=10)
        print("Search status:", r.status_code)
        if r.status_code != 200:
            print("Search failed.")
            return
            
        dramas = r.json()
        print(f"Found {len(dramas)} dramas.")
        if not dramas:
            return
            
        for d in dramas:
            print(f"  - Title: {d.get('title')} (ID: {d.get('id')})")
            
        target_id = dramas[0].get("id")
        target_title = dramas[0].get("title")
        print(f"\nLoading details for: {target_title} (ID: {target_id})...")
        
        detail_url = f"{BASE_URL}/api/DramaList/Drama/{target_id}?isq=false"
        r_detail = requests.get(detail_url, headers=HEADERS, timeout=10)
        detail_data = r_detail.json()
        
        episodes = detail_data.get("episodes", [])
        print(f"Loaded {len(episodes)} episodes.")
        if not episodes:
            return
            
        first_ep = episodes[0]
        ep_id = first_ep.get("id")
        ep_number = first_ep.get("number")
        print(f"First Episode: Number {ep_number} (ID: {ep_id})")
        
        # Now fetch the decryption key using Google Script from local.properties
        decryption_key_url = f"{KISSKH_DECRYPT_API}{ep_id}&version=2.8.10"
        print(f"\nFetching decryption key: {decryption_key_url}")
        r_key = requests.get(decryption_key_url, headers=HEADERS, timeout=15)
        print("Key API status:", r_key.status_code)
        key_data = r_key.json()
        kkey = key_data.get("key")
        print("Extracted Decryption Key (kkey):", kkey)
        
        if not kkey:
            print("Failed to get decryption key.")
            return
            
        # Get video source link
        source_url = f"{BASE_URL}/api/DramaList/Episode/{ep_id}.png?err=false&ts=&time=&kkey={kkey}"
        referer = f"{BASE_URL}/Drama/{target_title}/Episode-{ep_number}?id={target_id}&ep={ep_id}&page=0&pageSize=100"
        # URL encode title in referer just in case
        referer = referer.replace(" ", "-")
        
        print(f"\nRequesting stream sources: {source_url}")
        print(f"Referer: {referer}")
        
        source_headers = {
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Referer": referer
        }
        r_source = requests.get(source_url, headers=source_headers, timeout=15)
        print("Source API status:", r_source.status_code)
        source_data = r_source.json()
        print("Source API Response:", json.dumps(source_data, indent=2))
        
        video_url = source_data.get("Video")
        print(f"\n🎉 Kisskh Playback Link: {video_url}")
        
    except Exception as e:
        print("Error occurred:", e)

if __name__ == "__main__":
    main()
