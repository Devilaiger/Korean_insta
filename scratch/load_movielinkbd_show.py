import requests
from bs4 import BeautifulSoup

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
}

url = "https://a4aedt.movielinkbd.li/series/0pYFs7wNr3TZnv9XJNX7xGeXvq4f_VKCcVlCGLemUV6PclcVDWBTV8KXPFyJTm0Gmepu0V55mQ"
print(f"Loading detail page: {url}")
try:
    r = requests.get(url, headers=headers, timeout=15)
    print(f"Status: {r.status_code}")
    soup = BeautifulSoup(r.text, 'html.parser')
    
    # Let's find all episodes
    ep_cards = soup.select("div.ep-card, [data-ep]")
    print(f"Found {len(ep_cards)} ep-cards.")
    
    # Let's inspect the first few ep-cards
    for ep in ep_cards[:3]:
        ep_name = ep.get("data-ep") or ep.select_first("h1, h2, h3, h4, h5, h6").get_text().strip()
        print(f"\nEpisode: {ep_name}")
        links = ep.select("a[href*='/getLink/'], a[href*='/getWatch/']")
        for l in links:
            print(f"  Text: {l.get_text().strip()}, Href: {l['href']}")
            
except Exception as e:
    print("Error:", e)
