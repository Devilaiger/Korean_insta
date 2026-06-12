import requests
from bs4 import BeautifulSoup

def main():
    iframe_url = "https://goodstream.one/embed-8lxi680d3r3j.html"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Referer": "https://sometv127.top/"
    }
    
    try:
        print(f"Fetching embed url: {iframe_url}")
        resp = requests.get(iframe_url, headers=headers, timeout=15)
        print(f"Status: {resp.status_code}")
        
        soup = BeautifulSoup(resp.text, 'html.parser')
        
        # Search for m3u8 inside script tags
        scripts = soup.select("script")
        for idx, script in enumerate(scripts):
            content = script.string
            if content and "m3u8" in content:
                print(f"Found m3u8 in Script {idx+1}:")
                # Print any line containing master.m3u8 or similar
                for line in content.split("\n"):
                    if "m3u8" in line:
                        print(f"  {line.strip()}")
                        
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
