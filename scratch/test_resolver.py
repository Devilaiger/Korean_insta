import requests
from bs4 import BeautifulSoup
import re

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8",
    "Accept-Language": "en-US,en;q=0.9",
    "Referer": "https://movielinkbd.one/"
}

def get_base():
    try:
        r = requests.get("https://movielinkbd.one/", headers=headers, timeout=15)
        soup = BeautifulSoup(r.text, "html.parser")
        for a in soup.find_all("a"):
            text = a.text.lower()
            if "visit movielinkbd new site" in text or "new site" in text:
                return a["href"].rstrip("/")
    except Exception as e:
        print(f"Error getting base: {e}")
    return "https://gr4jr4.movielinkbd.li"

base = get_base()
print(f"Base: {base}")

# Let's search for "Human Vapor" on the active mirror
search_url = f"{base}/search?q=human+vapor"
print(f"Searching: {search_url}")
r = requests.get(search_url, headers=headers, timeout=15)
print(f"Search status: {r.status_code}")

soup = BeautifulSoup(r.text, "html.parser")
cards = soup.select("div.movie-item, div.item-box, div.film-item, div.post-item, .movie-card")
print(f"Found {len(cards)} search result cards")

# Find the first card with a series/movie link
detail_url = None
for card in cards:
    a = card.find("a", href=lambda h: h and ("/movie/" in h or "/series/" in h or "/anime/" in h))
    if a:
        href = a["href"]
        detail_url = href if href.startswith("http") else base + href
        print(f"Target Detail Page: {detail_url}")
        break

if not detail_url:
    # If no cards, try finding any series/movie link directly in HTML
    for a in soup.find_all("a", href=lambda h: h and ("/series/" in h or "/movie/" in h)):
        href = a["href"]
        detail_url = href if href.startswith("http") else base + href
        print(f"Fallback Detail Page: {detail_url}")
        break

if detail_url:
    r = requests.get(detail_url, headers=headers, timeout=15)
    print(f"Detail Page status: {r.status_code}")
    detail_soup = BeautifulSoup(r.text, "html.parser")
    
    # Let's test our ep-card parsing
    ep_cards = detail_soup.select("div.ep-card, [data-ep]")
    print(f"Found {len(ep_cards)} ep-cards")
    
    for card in ep_cards:
        ep_text = card.get("data-ep") or (card.find(["h1", "h2", "h3", "h4", "h5", "h6"]).text if card.find(["h1", "h2", "h3", "h4", "h5", "h6"]) else "")
        print(f"\n--- Episode: {ep_text.strip()} ---")
        card_links = card.find_all("a", href=lambda h: h and ("/getLink/" in h or "/getWatch/" in h))
        for a in card_links:
            href = a["href"]
            url = href if href.startswith("http") else base + href
            btn_text = a.text.strip()
            print(f"Link Button: {btn_text} -> {url}")
            
            # Let's fetch this link page and see what is in it!
            try:
                lr = requests.get(url, headers=headers, timeout=15)
                print(f"  Fetch status: {lr.status_code}")
                lsoup = BeautifulSoup(lr.text, "html.parser")
                
                # Check for direct file download
                file_anchor = lsoup.find("a", href=lambda h: h and "/file/" in h)
                if file_anchor:
                    fhref = file_anchor["href"]
                    file_url = fhref if fhref.startswith("http") else base + fhref
                    print(f"  [One-Click Link]: {file_url}")
                    
                    # Fetch file page
                    fr = requests.get(file_url, headers=headers, timeout=15)
                    print(f"    File Page status: {fr.status_code}")
                    unescaped_html = fr.text.replace(r"\/", "/")
                    m3u8s = re.findall(r'(https?://[^\s\'"]+\.m3u8[^\s\'"]*)', unescaped_html)
                    mp4s = re.findall(r'(https?://[^\s\'"]+\.(?:mp4|mkv)[^\s\'"]*)', unescaped_html)
                    print(f"    M3U8s in file page: {m3u8s}")
                    print(f"    MP4s in file page: {mp4s}")
                
                # Check for iframe (Watch Online style)
                video_src = lsoup.find("video") or lsoup.find("source") or lsoup.find("iframe")
                if video_src:
                    vsrc = video_src.get("src")
                    if vsrc:
                        stream_url = vsrc if vsrc.startswith("http") else base + vsrc
                        print(f"  [Embedded Player]: {stream_url}")
                        
                # Check for other links (e.g. xcloud/mcloud)
                for a2 in lsoup.find_all("a", href=True):
                    href2 = a2["href"]
                    if "xcloud" in href2 or "mcloud" in href2:
                        print(f"  [mCloud/XCloud Link]: {href2}")
                        # Fetch stream player page
                        stream_player_url = href2 if "/stream_" in href2 else href2.replace(".autos/", ".autos/stream_") # basic transform
                        xr = requests.get(stream_player_url, headers=headers, timeout=15)
                        print(f"    XCloud Player status: {xr.status_code}")
                        unescaped_x = xr.text.replace(r"\/", "/")
                        xm3u8s = re.findall(r'(https?://[^\s\'"]+\.m3u8[^\s\'"]*)', unescaped_x)
                        print(f"    XCloud resolved M3U8s: {xm3u8s}")
            except Exception as le:
                print(f"  Error fetching link: {le}")
            
            # Just do the first button for testing to keep it fast
            break
        # Just do the first episode card for testing
        break
else:
    print("Could not find detail page URL.")
