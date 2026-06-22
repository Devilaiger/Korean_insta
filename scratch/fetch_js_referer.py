import requests

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
})

# Get token first
r = session.get("https://dramafilez.jo3.org/api/stream/2171/0/")
if r.status_code != 200:
    print("Failed to get token")
    exit()

token = r.json().get("token")
print(f"Obtained token: {token}")

# Fetch play page to establish cookies/headers
play_url = f"https://dramafilez.jo3.org/play?token={token}"
r2 = session.get(play_url)
print("Play URL status:", r2.status_code)

import re
js_match = re.search(r'src="(/assets/index-[^"]+\.js)"', r2.text)
if js_match:
    js_path = js_match.group(1)
    js_url = "https://dramafilez.jo3.org" + js_path
    print("JS URL found:", js_url)
    
    # Try with exact referer
    r3 = session.get(js_url, headers={'Referer': play_url})
    print("Fetch JS with exact referer -> Status:", r3.status_code)
    print("Fetch JS with exact referer -> Length:", len(r3.text))
    
    # Try without referer
    r4 = requests.get(js_url)
    print("Fetch JS without referer -> Status:", r4.status_code)
else:
    print("JS path not found in play page")
