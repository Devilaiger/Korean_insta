import requests

def main():
    base_url = "https://api.hlowb.com"
    key_url = f"{base_url}/v0.1/system/getSecurityKey/1?channel=IndiaA&clientType=1&lang=en-US"
    
    app_ua = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36"
    headers = {
        "User-Agent": app_ua
    }
    
    print(f"Testing with User-Agent: {app_ua}")
    r = requests.get(key_url, headers=headers)
    print(f"Status: {r.status_code}")
    print(f"Response: {r.text}")

if __name__ == "__main__":
    main()
