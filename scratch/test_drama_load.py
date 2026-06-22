import requests
from bs4 import BeautifulSoup
import re

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/'
})

def main():
    query = "queen of tears"
    print(f"Searching for '{query}'...")
    r = session.get(f"https://dramafilez.jo3.org/search/?q={query}")
    print("Search status:", r.status_code)
    
    soup = BeautifulSoup(r.text, 'html.parser')
    cards = soup.select(".card-grid .card")
    print(f"Found {len(cards)} results")
    if not cards:
        return
        
    for card in cards:
        link = card.select_one("a").get("href")
        title = card.select_one("h3").text.strip()
        print(f"Result: {title} -> {link}")
        
    target_link = cards[0].select_one("a").get("href")
    full_url = f"https://dramafilez.jo3.org{target_link}"
    print(f"\nLoading details for {full_url}...")
    r_details = session.get(full_url)
    
    soup_details = BeautifulSoup(r_details.text, 'html.parser')
    watch_btn = soup_details.select_one(".bookmark-btn")
    watch_link = watch_btn.parent.get("href") if watch_btn and watch_btn.parent else None
    if not watch_link:
        watch_a = soup_details.find("a", href=lambda h: h and "/watch/" in h)
        watch_link = watch_a.get("href") if watch_a else None
        
    print("Watch link:", watch_link)
    if not watch_link:
        return
        
    watch_url = f"https://dramafilez.jo3.org{watch_link}"
    print(f"Loading watch page: {watch_url}")
    r_watch = session.get(watch_url)
    
    soup_watch = BeautifulSoup(r_watch.text, 'html.parser')
    ep_btns = soup_watch.select(".episode-grid a.ep-btn")
    print(f"Found {len(ep_btns)} episodes:")
    for btn in ep_btns:
        print(f"  {btn.text.strip()} -> {btn.get('href')}")
        
    if not ep_btns:
        return
        
    first_ep_href = ep_btns[0].get("href")
    first_ep_url = f"https://dramafilez.jo3.org{first_ep_href}"
    print(f"\nLoading first episode watch page: {first_ep_url}")
    r_ep = session.get(first_ep_url)
    
    streams = re.findall(r'loadStream\(\s*(\d+)\s*,\s*(\d+)\s*\)', r_ep.text)
    print(f"Found streams on page: {streams}")
    
    if not streams:
        print("No stream onclick handlers found in HTML!")
        # Let's print some HTML around where the streams usually are
        print("HTML length:", len(r_ep.text))
        soup_ep = BeautifulSoup(r_ep.text, 'html.parser')
        servers = soup_ep.select(".servers button")
        print(f"Found {len(servers)} servers elements:")
        for idx, s in enumerate(servers):
            print(f"  Server {idx}: {s.prettify()}")
        return
        
    # Test API stream call
    ep_id, server_idx = streams[0]
    stream_api_url = f"https://dramafilez.jo3.org/api/stream/{ep_id}/{server_idx}/"
    print(f"\nCalling Stream Token API: {stream_api_url}")
    r_token = session.get(stream_api_url, headers={'Referer': first_ep_url})
    print("Status:", r_token.status_code)
    print("Response:", r_token.text)

if __name__ == "__main__":
    main()
