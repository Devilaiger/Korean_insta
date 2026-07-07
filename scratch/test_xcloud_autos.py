import requests

url_redirected = "https://xcloud.autos/stream_713b90f8a31c486"
headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://xcloud.autos/713b90f8a31c486"
}

print(f"Requesting: {url_redirected}")
try:
    r = requests.get(url_redirected, headers=headers, timeout=15)
    print(f"Status: {r.status_code}")
    print(f"Content Length: {len(r.text)}")
    print(r.text[:500])
except Exception as e:
    print("Error:", e)
