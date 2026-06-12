import requests
from bs4 import BeautifulSoup
import re

def main():
    url = "https://sometv127.top/view/411"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }
    
    try:
        resp = requests.get(url, headers=headers, timeout=15)
        soup = BeautifulSoup(resp.text, 'html.parser')
        
        print("--- IFRAMES ---")
        for iframe in soup.select("iframe"):
            print(f"iframe: {iframe.prettify().strip()}")
            
        print("\n--- BUTTONS/LINKS FOR PLAYERS ---")
        for btn in soup.select("button, a"):
            if "player" in btn.text.lower() or "서버" in btn.text:
                print(f"element: {btn.prettify().strip()}")
                
        print("\n--- ALL SCRIPT TAGS ---")
        for idx, script in enumerate(soup.select("script")):
            src = script.get("src", "")
            content = script.string or ""
            print(f"Script {idx+1}: src='{src}', length={len(content)}")
            if content:
                print(content[:500])
                
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
