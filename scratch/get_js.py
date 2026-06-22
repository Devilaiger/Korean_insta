import requests

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/play'
})

r = session.get("https://dramafilez.jo3.org/assets/index-CDXAfQOC.js")
print("Status:", r.status_code)
print("Headers:", r.headers)
print("Content (first 500 chars):")
print(r.text[:500])
