import requests

url = "https://rezka.ag/series/melodrama/90031-stoykiy-doktor-2026.html"
headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
}

try:
    print("Fetching without headers...")
    resp1 = requests.get(url, timeout=10)
    print("Without headers code:", resp1.status_code)
    print("Without headers history:", resp1.history)
except Exception as e:
    print("Without headers failed:", e)

try:
    print("\nFetching with headers...")
    resp2 = requests.get(url, headers=headers, timeout=10)
    print("With headers code:", resp2.status_code)
    print("With headers history:", resp2.history)
except Exception as e:
    print("With headers failed:", e)
