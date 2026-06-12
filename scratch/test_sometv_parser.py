from bs4 import BeautifulSoup
import requests

def main():
    url = "https://sometv127.top/view/411"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }
    
    print(f"Fetching {url}...")
    try:
        resp = requests.get(url, headers=headers, timeout=15)
        print(f"Response status: {resp.status_code}")
        if resp.status_code != 200:
            print("Failed to fetch.")
            return
            
        soup = BeautifulSoup(resp.text, 'html.parser')
        
        title_el = soup.select_one("h1") or soup.select_one("h2")
        title = title_el.text.strip() if title_el else "No Title"
        print(f"Title: {title.encode('utf-8')}")
        
        # Test episode elements selector
        episode_elements = soup.select("div.grid a[href*=\"source=\"]")
        print(f"Found {len(episode_elements)} episode elements.")
        
        for index, el in enumerate(episode_elements):
            href = el.get('href', '')
            h4 = el.select_one("h4")
            label = h4.text.strip() if h4 else f"Episode {index + 1}"
            img = el.select_one("img")
            poster = img.get('src', '') if img else "No Poster"
            
            # Parse episode number
            import re
            ep_match = re.search(r"[Ee](\d+)", label)
            if ep_match:
                ep_num = int(ep_match.group(1))
            else:
                ep_num = len(episode_elements) - index
                
            print(f"Episode {index + 1}:")
            print(f"  Label: {label.encode('utf-8')}")
            print(f"  Parsed Num: {ep_num}")
            print(f"  Href: {href}")
            print(f"  Poster: {poster}")
            
    except Exception as e:
        import traceback
        traceback.print_exc()

if __name__ == "__main__":
    main()
