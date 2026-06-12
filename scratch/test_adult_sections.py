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

def query_subject_list(data_str):
    url = "https://api3.aoneroom.com/wefeed-mobile-bff/subject-api/list"
    
    main_parts = data_str.split(";")[0].split("|")
    pg = int(main_parts[0]) if len(main_parts) > 0 and main_parts[0].isdigit() else 1
    channel_id = main_parts[1] if len(main_parts) > 1 else ""
    
    options = {}
    if ";" in data_str:
        for part in data_str.split(";")[1:]:
            if "=" in part:
                k, v = part.split("=", 1)
                options[k] = v
                
    classify = options.get("classify", "All")
    country = options.get("country", "All")
    year = options.get("year", "All")
    genre = options.get("genre", "All")
    sort = options.get("sort", "ForYou")
    
    body_dict = {
        "page": pg,
        "perPage": 15,
        "channelId": channel_id,
        "classify": classify,
        "country": country,
        "year": year,
        "genre": genre,
        "sort": sort
    }
    json_body = json.dumps(body_dict, separators=(',', ':'))
    
    ts = str(int(time.time() * 1000))
    token = generate_x_client_token(ts)
    sig = generate_x_tr_signature("POST", "application/json", "application/json; charset=utf-8", url, body=json_body, timestamp=int(ts))
    
    headers = {
        "user-agent": "com.community.mbox.in/50020042 (Linux; U; Android 16; en_IN; sdk_gphone64_x86_64; Build/BP22.250325.006; Cronet/133.0.6876.3)",
        "accept": "application/json",
        "content-type": "application/json; charset=utf-8",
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
    
    try:
        resp = requests.post(url, headers=headers, data=json_body, timeout=10)
        return resp.json()
    except Exception as e:
        return {"error": str(e)}

sections = [
    ("Vivamax Movies", "1|1;classify=Vivamax;country=Philippines"),
    ("Hentai Anime", "1|1006;genre=Adult"),
    ("Tbonx Collections", "1|1;classify=Tbonx Collections"),
    ("Japanese 18+", "1|1;country=Japan;classify=18+"),
    ("Korean 18+", "1|1;country=Korea;classify=18+"),
    ("Chinese 18+", "1|1;country=China;classify=18+")
]

for name, data_str in sections:
    print(f"\n=== Querying {name} ({data_str}) ===")
    res = query_subject_list(data_str)
    if "data" in res and res["data"]:
        items = res["data"].get("items", [])
        print(f"Success! Got {len(items)} items.")
        for item in items[:3]:
            print(f"  * {item.get('title')}")
    else:
        print("Failed or empty:", res)
