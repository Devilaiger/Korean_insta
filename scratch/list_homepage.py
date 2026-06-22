import requests
from bs4 import BeautifulSoup

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/'
})

r = session.get("https://dramafilez.jo3.org/")
soup = BeautifulSoup(r.text, 'html.parser')

print("All links on homepage:")
cards = soup.select(".card")
print("Found cards:", len(cards))
for idx, card in enumerate(cards):
    title = card.select_one("h3").text.strip() if card.select_one("h3") else card.text.strip()
    link = card.select_one("a").get("href") if card.select_one("a") else None
    print(f"[{idx}] Title: {title}, Link: {link}")
