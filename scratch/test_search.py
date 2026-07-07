import requests
from bs4 import BeautifulSoup
import re

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
}

def get_base():
    try:
        r = requests.get("https://movielinkbd.one/", headers=headers, timeout=15)
        soup = BeautifulSoup(r.text, "html.parser")
        for a in soup.find_all("a"):
            text = a.text.lower()
            if "visit movielinkbd new site" in text or "new site" in text:
                return a["href"].rstrip("/")
        # Fallback
        return "https://gr4jr4.movielinkbd.li"
    except Exception as e:
        print(f"Error getting base: {e}")
        return "https://gr4jr4.movielinkbd.li"

base = get_base()
print(f"Using base mirror: {base}")

search_url = f"{base}/search?q=human+vapor"
print(f"Requesting search url: {search_url}")

r = requests.get(search_url, headers=headers, timeout=15)
print(f"Response status code: {r.status_code}")

soup = BeautifulSoup(r.text, "html.parser")

# Test selector 1: cards
cards = soup.select("div.movie-item, div.item-box, div.film-item, div.post-item, .movie-card")
print(f"Found {len(cards)} cards using select('div.movie-item, ...')")

for card in cards:
    a_tag = card.select_first("a[href*='/movie/'], a[href*='/series/'], a[href*='/anime/']") if hasattr(card, "select_first") else card.find("a", href=lambda h: h and any(x in h for x in ['/movie/', '/series/', '/anime/']))
    if a_tag:
        href = a_tag.get("href")
        title = card.find(class_=re.compile("title|movie-title")) or card.find(["h2", "h3"])
        title_text = title.text.strip() if title else a_tag.get("title", "").strip()
        print(f"Card result: {title_text} -> {href}")

# Test fallback selector: a tags wrapping img
movie_link_pattern = re.compile("/movie/|/series/|/anime/")
anchors = soup.find_all("a", href=lambda h: h and movie_link_pattern.search(h))
print(f"Found {len(anchors)} matching <a> anchors on page")
seen = set()
for a in anchors:
    href = a.get("href")
    if href in seen:
        continue
    seen.add(href)
    img = a.find("img")
    if img:
        title = a.get("title", "").strip() or a.text.strip()
        print(f"Anchor + Img result: {title} -> {href}")
