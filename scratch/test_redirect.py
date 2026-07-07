import requests

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
}

url = "https://mlbd.xcloud.asia/713b90f8a31c486"
print(f"Fetching {url}...")
try:
    r = requests.get(url, headers=headers, allow_redirects=True, timeout=15)
    print(f"Final URL: {r.url}")
    print(f"Status code: {r.status_code}")
    print("Redirect history:")
    for resp in r.history:
        print(f"  {resp.status_code} -> {resp.url}")
        
    # Let's see if the body contains anything or if it's 200
    if r.status_code == 200:
        print(f"Content length: {len(r.text)}")
        # Let's print some lines to see what is on the redirected page
        print("Page start:")
        print(r.text[:500])
except Exception as e:
    print(f"Error: {e}")
