import requests
from bs4 import BeautifulSoup
import re

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://a4aedt.movielinkbd.li/"
}

# Let's test the 720p and 1080p xcloud urls
urls = [
    "https://mlbd.xcloud.asia/stream_713b90f8a31c486",
    "https://mlbd.xcloud.asia/stream_2c45d76a9c90062"
]

for url in urls:
    print(f"\nFetching: {url}")
    try:
        r = requests.get(url, headers=headers, timeout=15)
        print(f"Status: {r.status_code}")
        unescaped = r.text.replace("\\/", "/")
        
        srcRegex = re.compile(r'const\s+SRC\s*=\s*["\'](https?://[^"\']+)["\']')
        watchRegex = re.compile(r'(https?://[^\s\'"]+/watch/[^\s\'"]*)')
        m3u8Regex = re.compile(r'(https?://[^\s\'"]+\.m3u8[^\s\'"]*)')
        mp4Regex = re.compile(r'(https?://[^\s\'"]+\.(?:mp4|mkv)[^\s\'"]*)')
        
        src_match = srcRegex.search(unescaped)
        watch_match = watchRegex.search(unescaped)
        m3u8_match = m3u8Regex.search(unescaped)
        mp4_match = mp4Regex.search(unescaped)
        
        if src_match:
            print(f"  Found via const SRC: {src_match.group(1)}")
        if watch_match:
            print(f"  Found via watch regex: {watch_match.group(1)}")
        if m3u8_match:
            print(f"  Found via m3u8 regex: {m3u8_match.group(1)}")
        if mp4_match:
            print(f"  Found via mp4 regex: {mp4_match.group(1)}")
    except Exception as ex:
        print(f"  Error: {ex}")
