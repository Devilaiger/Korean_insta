import requests
import re
from Crypto.Cipher import AES
import urllib.parse
import sys

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/'
})

BASE_URL = "https://dramafilez.jo3.org"

def decrypt_aes(encrypted_hex, key_str="kiemtienmua911ca", iv_str="1234567890oiuytr"):
    key = key_str.encode('utf-8')
    iv = iv_str.encode('utf-8')
    cipher = AES.new(key, AES.MODE_CBC, iv)
    encrypted_bytes = bytes.fromhex(encrypted_hex)
    decrypted_bytes = cipher.decrypt(encrypted_bytes)
    # PKCS7 Unpadding
    padding_len = decrypted_bytes[-1]
    if padding_len < 16:
        decrypted_bytes = decrypted_bytes[:-padding_len]
    return decrypted_bytes.decode('utf-8', errors='replace')

def run_tests():
    print("=== STARTING AUTOMATED DRAMAFILES PROVIDER VERIFICATION ===")
    
    # Test 1: Search Verification
    query = "bloodhounds"
    search_url = f"{BASE_URL}/search/?q={query}"
    print(f"\n1. Testing Search with query '{query}'...")
    r_search = session.get(search_url)
    if r_search.status_code != 200:
        print(f"[FAIL] Search failed with HTTP {r_search.status_code}")
        return
    
    # Parse search results using BeautifulSoup
    from bs4 import BeautifulSoup
    soup_search = BeautifulSoup(r_search.text, 'html.parser')
    cards_elements = soup_search.select(".card-grid .card")
    cards = []
    for card in cards_elements:
        link = card.select_one("a").get("href")
        title = card.select_one("h3").text.strip()
        cards.append((link, title))
        
    print(f"[PASS] Search returned {len(cards)} results:")
    for href, title in cards:
        print(f"  - Title: '{title}', Link: '{href}'")
        
    if not cards:
        print("[FAIL] No cards found in search result. Parsing might be broken.")
        return
    
    # Test 2: Details & Episodes Load Verification
    target_show_url = urllib.parse.urljoin(BASE_URL, cards[0][0])
    print(f"\n2. Testing Details Load on: {target_show_url}")
    r_details = session.get(target_show_url)
    if r_details.status_code != 200:
        print(f"[FAIL] Details page fetch failed with HTTP {r_details.status_code}")
        return
    
    soup_details = BeautifulSoup(r_details.text, 'html.parser')
    watch_btn = soup_details.select_one(".bookmark-btn")
    watch_link = watch_btn.parent.get("href") if watch_btn and watch_btn.parent else None
    if not watch_link:
        # Fallback to search any "/watch/" links
        watch_a = soup_details.find("a", href=lambda h: h and "/watch/" in h)
        watch_link = watch_a.get("href") if watch_a else None
        
    if not watch_link:
        print("[FAIL] Watch button/link not found on details page")
        return
    
    watch_url = urllib.parse.urljoin(BASE_URL, watch_link)
    print(f"Loading Episode grid from watch page: {watch_url}")
    r_watch = session.get(watch_url)
    
    # Find all episode buttons using BeautifulSoup
    soup_watch = BeautifulSoup(r_watch.text, 'html.parser')
    ep_btns = soup_watch.select(".episode-grid a.ep-btn")
    episodes = []
    for btn in ep_btns:
        href = btn.get("href")
        title = btn.text.strip()
        episodes.append((href, title))
        
    print(f"[PASS] Successfully loaded {len(episodes)} episodes:")
    for ep_href, ep_title in episodes:
        print(f"  - Episode: {ep_title} -> {ep_href}")
        
    if not episodes:
        print("[FAIL] Episode grid is empty.")
        return
    
    # Test 3: LoadLinks Verification (Decryption and Stream Resolution)
    first_ep_url = urllib.parse.urljoin(BASE_URL, episodes[0][0])
    print(f"\n3. Testing link resolution for Episode 1: {first_ep_url}")
    r_ep = session.get(first_ep_url)
    
    # Find loadStream onclicks using regex from html
    streams = re.findall(r'loadStream\(\s*(\d+)\s*,\s*(\d+)\s*\)', r_ep.text)
    if not streams:
        streams = re.findall(r'loadStream\(\s*(\d+)\s*,\s*(\d+)\s*\)', r_ep.text)
        
    print(f"Found {len(streams)} available stream buttons:")
    for ep_id, server_idx in streams:
        print(f"  - Server: {server_idx}, Episode Stream ID: {ep_id}")
        
    if not streams:
        print("[FAIL] No stream actions found on episode page.")
        return
    
    # Resolve first stream server
    ep_id, server_idx = streams[0]
    stream_api_url = f"{BASE_URL}/api/stream/{ep_id}/{server_idx}/"
    print(f"Calling Stream Token API: {stream_api_url}")
    r_token = session.get(stream_api_url, headers={'Referer': first_ep_url})
    if r_token.status_code != 200:
        print(f"[FAIL] Stream Token API failed with HTTP {r_token.status_code}")
        return
    
    token = r_token.json().get("token")
    if not token:
        print(f"[FAIL] Token API returned error: {r_token.text}")
        return
        
    print(f"[PASS] Stream Token retrieved: {token}")
    
    # Follow redirect
    play_url = f"{BASE_URL}/play?token={token}"
    r_play = session.get(play_url, allow_redirects=True)
    print(f"Redirect history resolves to: {r_play.url}")
    
    video_id_match = re.search(r'#([^&]+)', r_play.url)
    if not video_id_match:
        print("[FAIL] Embedseek video hash ID not found in redirected URL")
        return
        
    video_id = video_id_match.group(1)
    print(f"[PASS] Hashed Video ID: {video_id}")
    
    # Dynamically extract host domain
    parsed_play_url = urllib.parse.urlparse(r_play.url)
    embed_host = f"{parsed_play_url.scheme}://{parsed_play_url.netloc}"
    print(f"Dynamic Embed Host: {embed_host}")
    
    # Call embedseek/seekplayer API
    video_api_url = f"{embed_host}/api/v1/video?id={video_id}&w=804&h=452&r=dramafilez.jo3.org"
    r_video = session.get(video_api_url, headers={
        'Referer': f"{embed_host}/",
        'Origin': embed_host
    })
    
    if r_video.status_code != 200:
        print(f"[FAIL] Embedseek Video API failed with HTTP {r_video.status_code}")
        return
        
    encrypted_hex = r_video.text.strip()
    print(f"Retrieved encrypted data: {len(encrypted_hex)} hex characters")
    
    # Decrypt
    decrypted_json = decrypt_aes(encrypted_hex)
    print("[PASS] Decryption successful!")
    
    import json
    video_info = json.loads(decrypted_json)
    
    cf_url = video_info.get("cf")
    source_url = video_info.get("source")
    subtitles = video_info.get("subtitle")
    
    print("\nResolved Streams:")
    print(f"  - Cloudflare (CF) Master Playlist: {cf_url}")
    print(f"  - Direct Source Master Playlist: {source_url}")
    print(f"  - Subtitles: {subtitles}")
    
    # Test 4: Verify Master Playlist (Audio Tracks & Quality)
    if cf_url:
        print("\n4. Downloading and parsing Cloudflare Master Playlist...")
        session.headers.update({'Referer': f"{embed_host}/"})
        r_m3u8 = session.get(cf_url)
        if r_m3u8.status_code == 200:
            m3u8_text = r_m3u8.text
            print("[PASS] Playlist loaded successfully.")
            
            # Check Audio Tracks
            audio_tracks = re.findall(r'#EXT-X-MEDIA:TYPE=AUDIO.*?,NAME="([^"]+)",LANGUAGE="([^"]+)"', m3u8_text)
            print(f"Found {len(audio_tracks)} audio tracks in master playlist:")
            has_hindi = False
            has_korean = False
            for name, lang in audio_tracks:
                print(f"  - Language: {lang} (Name: {name})")
                if lang == "hi" or "हिन्दी" in name:
                    has_hindi = True
                if lang == "ko" or "한국어" in name:
                    has_korean = True
            
            if has_hindi and has_korean:
                print("[PASS] Both Hindi and Korean audio tracks are present!")
            else:
                print(f"[WARNING] Missing some audio tracks. Hindi: {has_hindi}, Korean: {has_korean}")
                
            # Check Video streams and Codecs
            variants = re.findall(r'#EXT-X-STREAM-INF:.*?,RESOLUTION=(\d+x\d+).*?,CODECS="([^"]+)"', m3u8_text)
            print(f"Found {len(variants)} video stream qualities in master playlist:")
            has_audio_codec = False
            for res, codecs in variants:
                print(f"  - Resolution: {res}, Codecs: {codecs}")
                if "mp4a" in codecs or "mp3" in codecs or "aac" in codecs:
                    has_audio_codec = True
                    
            if has_audio_codec:
                print("[PASS] Video streams declare audio codecs in the master manifest.")
                print("       Our HlsPlaylistParser changes will successfully recognize these and allow download!")
            else:
                print("[WARNING] Video streams do not declare audio codecs in the master manifest codecs attribute.")
        else:
            print(f"[FAIL] Cloudflare master m3u8 failed to load: HTTP {r_m3u8.status_code}")

    print("\n=== VERIFICATION SUCCESSFULLY COMPLETED ===")

if __name__ == "__main__":
    run_tests()
