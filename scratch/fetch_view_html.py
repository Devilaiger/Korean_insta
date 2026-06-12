import requests
from bs4 import BeautifulSoup

def main():
    url = "https://sometv127.top/view/411"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }
    
    try:
        resp = requests.get(url, headers=headers, timeout=15)
        soup = BeautifulSoup(resp.text, 'html.parser')
        
        # Let's search for heading containing "에피소드 목록"
        target = None
        for tag in soup.find_all(text=True):
            if "에피소드 목록" in tag:
                target = tag.parent
                break
                
        if target:
            # Let's find the nearest parent or sibling container
            # Go up until we find a container that contains 'grid' or has multiple links
            parent = target
            for _ in range(5):
                parent = parent.parent
                grid = parent.select_one("div.grid")
                if grid and grid.select("a"):
                    with open("scratch/view_grid.html", "w", encoding="utf-8") as f:
                        f.write(grid.prettify())
                    print("Successfully saved episode grid HTML to scratch/view_grid.html")
                    return
            print("Could not find episode grid under parent")
        else:
            print("Could not find '에피소드 목록' in page")
            
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
