import requests
from bs4 import BeautifulSoup
import re

session = requests.Session()
session.headers.update({
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8",
    "Accept-Language": "en-US,en;q=0.9",
})

print("1. Get home page...")
r1 = session.get("https://a4aedt.movielinkbd.li/", timeout=15)
print(f"Status: {r1.status_code}")

print("2. Get detail page...")
r2 = session.get("https://a4aedt.movielinkbd.li/series/0pYFs7wNr3TZnv9XJNX7xGeXvq4f_VKCcVlCGLemUV6PclcVDWBTV8KXPFyJTm0Gmepu0V55mQ", headers={"Referer": "https://a4aedt.movielinkbd.li/"}, timeout=15)
print(f"Status: {r2.status_code}")

print("3. Get 720p download getLink page...")
get_link_url = "https://a4aedt.movielinkbd.li/getLink/aWJpb3lERkx4TWJvTkVxSzhCMWRzTWZ4YkdhYml1RVlZREpFT29XUmVWREh6ZG1ycmJMOW1sd28wWkpDYThVZEY1cElLZW8rWSt4Y0lkaU9nRG82a1ZLUDNaZkVQVjlhdXZ6K1F5REhlemJFSnE4dzVJK3lWYklPSmlhSytjYncrOGFra1RCZ3JlVTZMaERndGxvempmWTZyT1dLNzMwejk4UGFMREpCUG5pTnMrK0ZDYWtiVXhhQWtYQkpYU3hGZFIyM2FjNVpoNHRaQjZUNFdqdzM1ZlZJUldkMkxEUzlySXhNVisxUUxMWTdGM1hVcExvM0tBZzNIbXM5RDJiVTdIcGVxTXUrUXNWdzN3V3lJek9aMEtFUDBhOXdyUS9ySGl3T0VoYm1NT2M9"
r3 = session.get(get_link_url, headers={"Referer": "https://a4aedt.movielinkbd.li/series/0pYFs7wNr3TZnv9XJNX7xGeXvq4f_VKCcVlCGLemUV6PclcVDWBTV8KXPFyJTm0Gmepu0V55mQ"}, timeout=15)
print(f"Status: {r3.status_code}")

print("4. Get xcloud page...")
xcloud_url = "https://mlbd.xcloud.asia/stream_713b90f8a31c486"
r4 = session.get(xcloud_url, headers={"Referer": get_link_url}, timeout=15)
print(f"Status: {r4.status_code}")

if r4.status_code == 200:
    unescaped = r4.text.replace("\\/", "/")
    print("XCloud HTML len:", len(unescaped))
    srcRegex = re.compile(r'const\s+SRC\s*=\s*["\'](https?://[^"\']+)["\']')
    m3u8Regex = re.compile(r'(https?://[^\s\'"]+\.m3u8[^\s\'"]*)')
    
    src_match = srcRegex.search(unescaped)
    m3u8_match = m3u8Regex.search(unescaped)
    if src_match:
        print("Stream via const SRC:", src_match.group(1))
    if m3u8_match:
        print("Stream via m3u8 regex:", m3u8_match.group(1))
