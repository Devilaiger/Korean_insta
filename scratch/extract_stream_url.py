from curl_cffi import requests
import re

url = "https://xcloud.autos/stream_713b90f8a31c486"
headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://mlbd.xcloud.asia/713b90f8a31c486"
}

r = requests.get(url, headers=headers, impersonate="chrome124")
html = r.text
unescaped = html.replace("\\/", "/")

print("Searching for stream sources in JS:")
# Let's find any jwplayer setup or sources block
sources_match = re.search(r'sources:\s*\[(.*?)\]', unescaped, re.DOTALL)
if sources_match:
    print("Found sources block:")
    print(sources_match.group(0))
else:
    print("sources block not found. Searching for m3u8 or mp4 links:")
    links = re.findall(r'(https?://[^\s\'"]+\.(?:m3u8|mp4|mkv)[^\s\'"]*)', unescaped)
    for l in links:
        print("  *", l)
        
    print("\nSearching for any API/redirect links:")
    api_links = re.findall(r'["\'](/apis/redirect/[^"\']+)["\']', unescaped)
    for al in api_links:
        print("  *", al)
