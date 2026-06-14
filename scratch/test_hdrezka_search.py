import requests

url = "https://rezka.ag/search/?do=search&subaction=search&q=doctor"
headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
}

try:
    print("Fetching search with headers...")
    resp = requests.get(url, headers=headers, timeout=10)
    print("Search Code:", resp.status_code)
except Exception as e:
    print("Search failed:", e)
