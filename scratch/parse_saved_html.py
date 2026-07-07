from bs4 import BeautifulSoup
import re

files = ["720p.html", "1080p.html"]

for fn in files:
    print(f"\n==================== {fn} ====================")
    try:
        with open(f"scratch/{fn}", "r", encoding="utf-8") as f:
            html = f.read()
            soup = BeautifulSoup(html, "html.parser")
            
            # Print page title
            title = soup.title.get_text().strip() if soup.title else "No Title"
            print(f"Title: {title}")
            
            # Print headers
            for h in soup.find_all(['h1', 'h2', 'h3']):
                print(f"Header ({h.name}): {h.get_text().strip()}")
                
            # Print all links
            print("\nAll Links:")
            for a in soup.find_all('a', href=True):
                try:
                    print(f"  Text: '{a.get_text().strip()}', Href: '{a['href']}'")
                except Exception:
                    print(f"  Href: '{a['href']}' [encoding issue with text]")
                
            # Find scripts with SRC
            print("\nScripts containing SRC or stream:")
            srcRegex = re.compile(r'(const\s+SRC\s*=.*|var\s+subtitleTracks\s*=.*|sources\s*=.*)', re.IGNORECASE)
            for script in soup.find_all('script'):
                script_text = script.get_text()
                for line in script_text.split('\n'):
                    if srcRegex.search(line):
                        print(f"  Line: {line.strip()}")
                        
    except Exception as e:
        print(f"Error reading {fn}: {e}")
