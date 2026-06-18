import requests
from bs4 import BeautifulSoup
import sys

def test_url(url):
    print(f"\nFetching {url}")
    headers = {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'
    }
    try:
        r = requests.get(url, headers=headers, timeout=10)
        print("Status code:", r.status_code)
        if r.status_code == 200:
            soup = BeautifulSoup(r.text, 'html.parser')
            video_cards = soup.select('div.video-card a[href*="/view/"]')
            print("div.video-card a[href*='/view/'] count:", len(video_cards))
            if video_cards:
                print("First video card title:", video_cards[0].text.strip())
            return True
    except Exception as e:
        print(f"Error fetching {url}: {e}")
    return False

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass

    test_url('https://sometv129.top/video?category1=2')
    test_url('https://sometv128.top/video?category1=2')

if __name__ == '__main__':
    main()
