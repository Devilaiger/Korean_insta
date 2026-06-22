import requests
from bs4 import BeautifulSoup

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/'
})

show_url = "https://dramafilez.jo3.org/bloodhounds_season_2/"
print(f"Fetching details page: {show_url}")
r = session.get(show_url)
soup = BeautifulSoup(r.text, 'html.parser')

watch_btn = soup.select_one(".bookmark-btn")
watch_link = watch_btn.parent.get("href") if watch_btn and watch_btn.parent else None
if not watch_link:
    # Try finding any link with "/watch/"
    watch_link = soup.find("a", href=lambda h: h and "/watch/" in h)
    watch_link = watch_link.get("href") if watch_link else None

print("Resolved Watch Link:", watch_link)
if watch_link:
    import urllib.parse
    watch_url = urllib.parse.urljoin(show_url, watch_link)
    print(f"Fetching watch page: {watch_url}")
    r_watch = session.get(watch_url)
    soup_watch = BeautifulSoup(r_watch.text, 'html.parser')
    
    # Let's search for the episode grid
    grid = soup_watch.select(".episode-grid")
    print("Found grids:", len(grid))
    for idx, g in enumerate(grid):
        print(f"Grid {idx} HTML (first 300 chars):", str(g)[:300])
        links = g.select("a")
        print(f"Found {len(links)} links inside grid {idx}:")
        for l in links[:5]:
            print(f"  - href: {l.get('href')}, text: {l.text.strip()}, classes: {l.get('class')}")
            
    # If no grid found, print all watch links
    if not grid:
        all_links = soup_watch.find_all("a")
        watch_links = [l for l in all_links if l.get("href") and "/watch/" in l.get("href")]
        print(f"Found {len(watch_links)} total watch links on watch page:")
        for l in watch_links[:10]:
            print(f"  - href: {l.get('href')}, text: {l.text.strip()}")
