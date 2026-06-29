import requests
import time
import json
import hashlib
import hmac
import base64
import sys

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
    from urllib.parse import urlparse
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

def main():
    # 1. Fetch token from list API
    url_list = "https://api3.aoneroom.com/wefeed-mobile-bff/subject-api/list"
    ts = str(int(time.time() * 1000))
    json_body = '{"page":1,"perPage":15,"channelId":"1","classify":"All","country":"All","year":"All","genre":"All","sort":"ForYou"}'
    
    token = generate_x_client_token(ts)
    sig = generate_x_tr_signature("POST", "application/json", "application/json", url_list, body=json_body, timestamp=int(ts))
    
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
    
    print("Requesting subject-api/list...")
    resp_list = requests.post(url_list, data=json_body, headers=headers)
    print("List response headers:", dict(resp_list.headers))
    
    x_user_str = resp_list.headers.get("x-user")
    if not x_user_str:
        print("No x-user header returned!")
        return
        
    x_user = json.loads(x_user_str)
    auth_token = x_user.get("token")
    print(f"Extracted token: {auth_token[:30]}...")
    
    # 2. Query details API with token
    url_get = "https://api3.aoneroom.com/wefeed-mobile-bff/subject-api/get?subjectId=7982193290621897232"
    ts_get = str(int(time.time() * 1000))
    token_get = generate_x_client_token(ts_get)
    sig_get = generate_x_tr_signature("GET", "application/json", "application/json", url_get, timestamp=int(ts_get))
    
    headers_get = {
        "user-agent": "com.community.mbox.in/50020042 (Linux; U; Android 16; en_IN; sdk_gphone64_x86_64; Build/BP22.250325.006; Cronet/133.0.6876.3)",
        "accept": "application/json",
        "content-type": "application/json",
        "connection": "keep-alive",
        "x-client-token": token_get,
        "x-tr-signature": sig_get,
        "x-client-info": headers["x-client-info"],
        "x-client-status": "0",
        "Authorization": f"Bearer {auth_token}"
    }
    
    print("Requesting subject-api/get with Authorization...")
    resp_get = requests.get(url_get, headers=headers_get)
    print("GET status:", resp_get.status_code)
    print("GET body:", resp_get.text[:1000])

if __name__ == "__main__":
    main()
