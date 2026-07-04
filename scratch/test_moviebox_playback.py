import sys
import time
import hashlib
import hmac
import base64
import requests
import json
from urllib.parse import urlparse

sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

# Same secret key as MovieBoxProvider
first_decode = base64.b64decode("NzZpUmwwN3MweFNOOWpxbUVXQXQ3OUVCSlp1bElRSXNWNjRGWnIyTw==").decode('utf-8')
secret_key_default = base64.b64decode(first_decode)

def md5_bytes(data):
    return hashlib.md5(data).hexdigest()

def generate_x_client_token(timestamp):
    reversed_ts = timestamp[::-1]
    h = md5_bytes(reversed_ts.encode('utf-8'))
    return f"{timestamp},{h}"

def build_canonical_string(method, accept, content_type, url, body, timestamp):
    parsed = urlparse(url)
    path = parsed.path
    query = ""
    if parsed.query:
        params = []
        for pair in parsed.query.split('&'):
            if '=' in pair:
                k, v = pair.split('=', 1)
                params.append((k, v))
            else:
                params.append((pair, ""))
        params.sort(key=lambda x: x[0])
        query = "&".join(f"{k}={v}" for k, v in params)
    canonical_url = f"{path}?{query}" if query else path
    body_bytes = body.encode('utf-8') if body else b""
    body_hash = md5_bytes(body_bytes[:102400]) if body_bytes else ""
    body_length = str(len(body_bytes)) if body_bytes else ""
    canonical = f"{method.upper()}\n{accept or ''}\n{content_type or ''}\n{body_length}\n{timestamp}\n{body_hash}\n{canonical_url}"
    return canonical

def generate_x_tr_signature(method, accept, content_type, url, body=None, timestamp=None):
    if timestamp is None:
        timestamp = int(time.time() * 1000)
    canonical = build_canonical_string(method, accept, content_type, url, body, timestamp)
    h = hmac.new(secret_key_default, canonical.encode('utf-8'), hashlib.md5)
    sig_b64 = base64.b64encode(h.digest()).decode('utf-8')
    return f"{timestamp}|2|{sig_b64}"

def query_ranking_list():
    # Fetch top ranking Korean dramas
    url = "https://api3.aoneroom.com/wefeed-mobile-bff/tab/ranking-list?tabId=0&categoryType=7878715743607948784&page=1&perPage=15"
    ts = str(int(time.time() * 1000))
    token = generate_x_client_token(ts)
    sig = generate_x_tr_signature("GET", "application/json", "application/json", url, timestamp=int(ts))
    
    headers = {
        "user-agent": "com.community.mbox.in/50020042 (Linux; U; Android 16; en_IN; sdk_gphone64_x86_64; Build/BP22.250325.006; Cronet/133.0.6876.3)",
        "accept": "application/json",
        "content-type": "application/json",
        "connection": "keep-alive",
        "x-client-token": token,
        "x-tr-signature": sig,
        "x-client-info": json.dumps({
            "package_name": "com.community.mbox.in",
            "version_name": "3.0.03.0529.03",
            "version_code": 50020042,
            "os": "android",
            "os_version": "16",
            "device_id": "c00df00ddeadbeef",
            "install_store": "ps",
            "gaid": "d7578036d13336cc",
            "brand": "google",
            "model": "Pixel 6",
            "system_language": "en",
            "net": "NETWORK_WIFI",
            "region": "IN",
            "timezone": "Asia/Calcutta",
            "sp_code": ""
        }, separators=(',', ':')),
        "x-client-status": "0",
    }
    
    resp = requests.get(url, headers=headers, timeout=10)
    return resp.json()

def main():
    print("=== STARTING MOVIEBOX STREAM EXTRACTION ===")
    
    res = query_ranking_list()
    subjects = res.get("data", {}).get("subjects", [])
    if not subjects:
        print("No subjects found.")
        print("Raw response:", res)
        return
        
    first_subject = subjects[0]
    print("First Subject Keys/Values:", json.dumps(first_subject, indent=2))
    subject_id = first_subject.get("id") or first_subject.get("subjectId") or first_subject.get("targetId")
    title = first_subject.get("title")
    print(f"Target Subject: '{title}' (ID: {subject_id})")
    
    # Fetch token
    token_url = "https://api3.aoneroom.com/wefeed-mobile-bff/tab-operating?page=1&tabId=0&version="
    ts = str(int(time.time() * 1000))
    x_token = generate_x_client_token(ts)
    sig = generate_x_tr_signature("GET", "application/json", "application/json", token_url, timestamp=int(ts))
    
    headers = {
        "user-agent": "com.community.mbox.in/50020042 (Linux; U; Android 16; en_IN; sdk_gphone64_x86_64; Build/BP22.250325.006; Cronet/133.0.6876.3)",
        "accept": "application/json",
        "content-type": "application/json",
        "connection": "keep-alive",
        "x-client-token": x_token,
        "x-tr-signature": sig,
        "x-client-info": json.dumps({
            "package_name": "com.community.mbox.in",
            "version_name": "3.0.03.0529.03",
            "version_code": 50020042,
            "os": "android",
            "os_version": "16",
            "device_id": "c00df00ddeadbeef",
            "install_store": "ps",
            "gaid": "d7578036d13336cc",
            "brand": "google",
            "model": "Pixel 6",
            "system_language": "en",
            "net": "NETWORK_WIFI",
            "region": "IN",
            "timezone": "Asia/Calcutta",
            "sp_code": ""
        }, separators=(',', ':')),
        "x-client-status": "0",
        "x-play-mode": "2"
    }
    
    r_tab = requests.get(token_url, headers=headers, timeout=10)
    x_user = r_tab.headers.get("x-user")
    token = ""
    if x_user:
        user_info = json.loads(x_user)
        token = user_info.get("token", "")
    print("Token fetched:", token[:30] + "...")
    
    # Request play-info
    # Let's test Season 1, Episode 1
    play_url = f"https://api3.aoneroom.com/wefeed-mobile-bff/subject-api/play-info?subjectId={subject_id}&se=1&ep=1"
    ts = str(int(time.time() * 1000))
    x_token = generate_x_client_token(ts)
    sig = generate_x_tr_signature("GET", "application/json", "application/json", play_url, timestamp=int(ts))
    
    play_headers = {
        "Authorization": f"Bearer {token}",
        "user-agent": "com.community.oneroom/50020088 (Linux; U; Android 13; en_US; Pixel 6; Build/TQ3A.230901.001; Cronet/145.0.7582.0)",
        "accept": "application/json",
        "content-type": "application/json",
        "connection": "keep-alive",
        "x-client-token": x_token,
        "x-tr-signature": sig,
        "x-client-info": json.dumps({
            "package_name": "com.community.oneroom",
            "version_name": "3.0.13.0325.03",
            "version_code": 50020088,
            "os": "android",
            "os_version": "13",
            "install_ch": "ps",
            "device_id": "c00df00ddeadbeef",
            "install_store": "ps",
            "gaid": "1b2212c1-dadf-43c3-a0c8-bd6ce48ae22d",
            "brand": "google",
            "model": "Pixel 6",
            "system_language": "en",
            "net": "NETWORK_WIFI",
            "region": "US",
            "timezone": "Asia/Calcutta",
            "sp_code": "",
            "X-Play-Mode": "1",
            "X-Idle-Data": "1",
            "X-Family-Mode": "0",
            "X-Content-Mode": "0"
        }, separators=(',', ':')),
        "x-client-status": "0"
    }
    
    r_play = requests.get(play_url, headers=play_headers, timeout=10)
    print("Play API Status:", r_play.status_code)
    play_data = r_play.json()
    
    streams = play_data.get("data", {}).get("streams", [])
    print(f"Found {len(streams)} stream options.")
    for stream in streams:
        stream_url = stream.get("url")
        resolutions = stream.get("resolutions")
        format_type = stream.get("format")
        sign_cookie = stream.get("signCookie")
        
        print(f"\n🎉 MovieBox Playback Link ({resolutions}):")
        print(f"  - URL: {stream_url}")
        print(f"  - Format: {format_type}")
        print(f"  - SignCookie: {sign_cookie}")
        
        # Test fetching stream header
        if stream_url:
            headers_verify = {
                "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
            }
            if sign_cookie:
                headers_verify["Cookie"] = sign_cookie
            try:
                r_verify = requests.head(stream_url, headers=headers_verify, timeout=5, allow_redirects=True)
                print(f"  - [Verified] Response status: {r_verify.status_code}")
            except Exception as e:
                print(f"  - [Verify Failed]: {e}")

if __name__ == "__main__":
    main()
