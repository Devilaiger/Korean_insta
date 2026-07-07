from bs4 import BeautifulSoup
import re

with open("scratch/file_page.html", "r", encoding="utf-8") as f:
    html = f.read()

soup = BeautifulSoup(html, "html.parser")

print("--- 1. Testing video and iframe tags ---")
for video in soup.find_all("video"):
    print(f"Video tag: {video}")
for source in soup.find_all("source"):
    print(f"Source tag: {source}")
for iframe in soup.find_all("iframe"):
    print(f"Iframe tag: {iframe}")

print("\n--- 2. Testing anchors ---")
for a in soup.find_all("a", href=True):
    href = a["href"]
    text = a.text.strip()
    # print if not empty and contains links
    if len(text) > 0 and not href.startswith("#"):
        print(f"Anchor: {text} -> {href}")

print("\n--- 3. Testing script tags containing urls ---")
for script in soup.find_all("script"):
    text = script.text
    if text:
        urls = re.findall(r'(https?://[^\s\'"]+)', text)
        if urls:
            print(f"Script containing URLs:")
            for url in urls[:10]: # Print first 10 urls
                print(f"  {url}")

print("\n--- 4. Testing player-related scripts ---")
for script in soup.find_all("script"):
    text = script.text
    if text and any(x in text for x in ["player", "setup", "file", "play", "jwplayer"]):
        print(f"Player script snippet:")
        for line in text.splitlines():
            if any(x in line for x in ["file", "url", "player", "src", "setup", "source", "config"]):
                print(f"  {line.strip()[:100]}")
