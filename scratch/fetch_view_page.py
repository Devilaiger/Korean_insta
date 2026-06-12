import requests
from bs4 import BeautifulSoup
import sys

def main():
    url = "https://sometv127.top/view/411"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }
    
    output = []
    output.append(f"Fetching {url}...")
    try:
        resp = requests.get(url, headers=headers, timeout=15)
        output.append(f"Response status: {resp.status_code}")
        if resp.status_code != 200:
            return
            
        soup = BeautifulSoup(resp.text, 'html.parser')
        
        # Print first <h1> or <h2> title
        h1 = soup.select_one("h1")
        output.append(f"Title: {h1.text.strip() if h1 else 'None'}")
        
        # Let's find the episode list div or grid
        # The selector in SomeTVProvider was: "div.grid a[href*=source=0]"
        # Let's search for any 'a' elements containing '/view/' or '?source='
        a_tags = soup.select("a")
        episode_links = []
        for a in a_tags:
            href = a.get('href', '')
            if '/view/' in href or '?source=' in href:
                episode_links.append(a)
                
        output.append(f"Found {len(episode_links)} links with '/view/' or '?source=' in href:")
        for index, a in enumerate(episode_links):
            h4 = a.select_one("h4")
            title = h4.text.strip() if h4 else a.text.strip()
            output.append(f"Link {index+1}: {a.get('href')} | Text/Title: {title}")
            
    except Exception as e:
        output.append(f"Error: {e}")

    with open("scratch/fetch_view_page.txt", "w", encoding="utf-8") as f:
        for line in output:
            f.write(line + "\n")
            
    print("Done. Saved to scratch/fetch_view_page.txt")

if __name__ == "__main__":
    main()
