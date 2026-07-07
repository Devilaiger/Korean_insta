import requests
from bs4 import BeautifulSoup
import sys

# Ensure UTF-8 output
sys.stdout.reconfigure(encoding='utf-8')

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8",
    "Accept-Language": "en-US,en;q=0.9",
    "Referer": "https://movielinkbd.one/"
}

def get_base():
    return "https://a4aedt.movielinkbd.li"

base = get_base()
print(f"Base: {base}")

# Search and get detail page
detail_url = "https://a4aedt.movielinkbd.li/series/0pYFs7wNr3TZnv9XJNX7xGeXvq4f_VKCcVlCGLemUV6PclcVDWBTV8KXPFyJTm0Gmepu0V55mQ"
r = requests.get(detail_url, headers=headers, timeout=15)
detail_soup = BeautifulSoup(r.text, "html.parser")

ep_cards = detail_soup.select("div.ep-card, [data-ep]")
print(f"Found {len(ep_cards)} ep-cards")

# Let's inspect the first ep-card (usually Episode 8 or whatever is first)
if ep_cards:
    card = ep_cards[0]
    ep_text = card.get("data-ep") or (card.find(["h1", "h2", "h3", "h4", "h5", "h6"]).text if card.find(["h1", "h2", "h3", "h4", "h5", "h6"]) else "")
    print(f"\nEpisode: {ep_text.strip()}")
    
    card_links = card.find_all("a", href=lambda h: h and ("/getLink/" in h or "/getWatch/" in h))
    print(f"Total buttons on this card: {len(card_links)}")
    
    for a in card_links:
        href = a["href"]
        url = href if href.startswith("http") else base + href
        btn_text = a.text.strip()
        print(f"\n================ BUTTON: {repr(btn_text)} -> {url} ================")
        
        try:
            lr = requests.get(url, headers=headers, timeout=15)
            print(f"Fetch status: {lr.status_code}")
            lsoup = BeautifulSoup(lr.text, "html.parser")
            
            # Print all anchor links in the page
            print("Anchors on this page:")
            for a2 in lsoup.find_all("a", href=True):
                href2 = a2["href"]
                text2 = a2.text.strip()
                print(f"  - [{repr(text2)}] -> {href2}")
                
            # Check for script tag patterns
            print("Script tags contents snippet:")
            for script in lsoup.find_all("script"):
                text = script.text
                if text:
                    for line in text.splitlines():
                        if any(k in line for k in ["const SRC", "watch", "stream", "file", "player"]):
                            print(f"    JS: {repr(line.strip()[:120])}")
        except Exception as ex:
            print(f"Error fetching button: {ex}")
