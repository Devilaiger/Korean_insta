try:
    from curl_cffi import requests
    print("curl_cffi is installed!")
except ImportError:
    print("curl_cffi is NOT installed.")
    import sys
    sys.exit(0)

url = "https://xcloud.autos/stream_713b90f8a31c486"
headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://mlbd.xcloud.asia/713b90f8a31c486"
}

print(f"Requesting via curl_cffi: {url}")
try:
    r = requests.get(url, headers=headers, impersonate="chrome124", timeout=15)
    print(f"Status: {r.status_code}")
    print(f"Length: {len(r.text)}")
    if r.status_code == 200:
        print("Success!")
        print(r.text[:500])
        if "sources:" in r.text:
            print("Found sources!")
    else:
        print("Failed, content starts with:")
        print(r.text[:200])
except Exception as e:
    print("Error:", e)
