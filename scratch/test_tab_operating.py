import requests
import time
import hmac
import hashlib
import base64
import json
import sys
from urllib.parse import urlparse

try:
    sys.stdout.reconfigure(encoding='utf-8')
except Exception:
    pass

secret_key_default = base64.b64decode(base64.b64decode("NzZpUmwwN3MweFNOOWpxbUVXQXQ3OUVCSlp1bElRSXNWNjRGWnIyTw==").decode('utf-8'))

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
    canonical = build_canonical_string(method, accept, content_type, url, body, timestamp)
    h = hmac.new(secret_key_default, canonical.encode('utf-8'), hashlib.md5)
    sig_b64 = base64.b64encode(h.digest()).decode('utf-8')
    return f"{timestamp}|2|{sig_b64}"

def test_tab_operating():
    url = "https://api3.aoneroom.com/wefeed-mobile-bff/tab-operating?page=1&tabId=0&version="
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
        "x-play-mode": "2"
    }

    try:
        resp = requests.get(url, headers=headers, timeout=10)
        print("Tab operating status:", resp.status_code)
        data = resp.json().get("data", {})
        for item in data.get("items", []):
            print(f"- Title: {item.get('title')}, Type: {item.get('type')}")
    except Exception as e:
        print("Error:", str(e))

if __name__ == "__main__":
    test_tab_operating()
