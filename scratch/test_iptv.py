import requests
import sys

sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

def main():
    print("=== STARTING IPTV PLAYER PLAYBACK VERIFICATION ===")
    url = "https://raw.githubusercontent.com/phisher98/TVVVV/main/15APR2024.m3u"
    
    try:
        r = requests.get(url, timeout=10)
        print("M3U Playlist fetch status:", r.status_code)
        if r.status_code != 200:
            print("Failed to fetch IPTV playlist.")
            return
            
        lines = r.text.splitlines()
        print(f"M3U total lines: {len(lines)}")
        
        # Parse first few stream links
        stream_links = []
        for line in lines:
            if line.strip().startswith("http"):
                stream_links.append(line.strip())
                
        print(f"Found {len(stream_links)} stream links in playlist.")
        
        # Test first 3 links
        tested = 0
        for link in stream_links[:5]:
            print(f"\nTesting stream link: {link}")
            try:
                r_verify = requests.head(link, timeout=5, allow_redirects=True)
                print(f"Response Code: {r_verify.status_code}")
                if r_verify.status_code == 200:
                    print(f"🎉 SUCCESS! Playback Link is active: {link}")
                    tested += 1
                    if tested >= 2:
                        break
            except Exception as e:
                print(f"Verification failed: {e}")
                
    except Exception as e:
        print("Error occurred:", e)

if __name__ == "__main__":
    main()
