import requests
from bs4 import BeautifulSoup
import re

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://movielinkbd.one/"
}

get_watch_url = "https://a4aedt.movielinkbd.li/getWatch/WEdGVC8xSFM1YXdBZDI5MWNlU3I0QURFVGNHMndHQnMzYnZuaGZlS2dQVGFDTzB6SndRVGgvRFpsYk8raFVQNW02Q1ppMEREUGtPejJUTkpSQVBHNm01WnIyU20rTFo5akpLL29mZVRVUmhIRkcyWjV4MzFrd281MnlSYXF2WmpaamczRFVsQXQvRjhmZVNvN2VOTW5Kb3NMdnZLNU1UU0tKK1ZETlFub3lqS2pTT0g0dzNUTHYxYUxWTWhJbTFKeG1CcEVFY3FvZUJ0RzhXdDFsOFJhazJxWkR6YUZKMUJ1M2Jrc3ppZUU4cGczYzBIUTBRb3BxOTRQanhvdGhwSXpEaGVPRytwdXpXeGpMM0lEU0k5aE04Q3dKeWswRkN5cUtWZkNYckYzOFk9"

r = requests.get(get_watch_url, headers=headers, timeout=15)
print(f"Status: {r.status_code}")
soup = BeautifulSoup(r.text, "html.parser")

# Find the watch link
watch_anchor = soup.find("a", href=lambda h: h and "/watch/" in h)
watch_url = None
if watch_anchor:
    href = watch_anchor["href"]
    watch_url = href if href.startswith("http") else "https://a4aedt.movielinkbd.li" + href
    print(f"Found watch URL from anchor: {watch_url}")
else:
    # Look for var target = "/watch/..." in scripts
    for script in soup.find_all("script"):
        m = re.search(r'target\s*=\s*["\'](/watch/[^"\']+)["\']', script.text)
        if m:
            watch_url = "https://a4aedt.movielinkbd.li" + m.group(1)
            print(f"Found watch URL from JS: {watch_url}")
            break

if watch_url:
    # Now fetch the watch URL
    wr = requests.get(watch_url, headers=headers, timeout=15)
    print(f"Watch page fetch status: {wr.status_code}")
    wsoup = BeautifulSoup(wr.text, "html.parser")
    
    # Let's search for const SRC or any /watch/ URL
    unescaped = wr.text.replace("\\/", "/")
    srcRegex = re.compile(r'const\s+SRC\s*=\s*["\'](https?://[^"\']+)["\']')
    watchRegex = re.compile(r'(https?://[^\s\'"]+/watch/[^\s\'"]*)')
    
    src_match = srcRegex.search(unescaped)
    watch_match = watchRegex.search(unescaped)
    
    if src_match:
        print(f"Found stream via const SRC: {src_match.group(1)}")
    if watch_match:
        print(f"Found stream via watch regex: {watch_match.group(1)}")
else:
    print("No watch URL found.")
