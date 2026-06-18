import requests
from bs4 import BeautifulSoup
import sys

def test_search(base_url, query):
    url = f"{base_url}/search?q={query}"
    headers = {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'
    }
    try:
        r = requests.get(url, headers=headers, timeout=10)
        if r.status_code == 200:
            soup = BeautifulSoup(r.text, 'html.parser')
            video_cards = soup.select('div.video-card')
            if video_cards:
                print("--- First Card HTML ---")
                print(video_cards[0].prettify())
                print("-----------------------")
            else:
                print("No video-cards found.")
    except Exception as e:
        import traceback
        traceback.print_exc()

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass
    test_search('https://sometv129.top', '붉은')

if __name__ == '__main__':
    main()
