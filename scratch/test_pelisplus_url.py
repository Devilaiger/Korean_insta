import requests

def test_pelisplus():
    mainUrl = "https://embed69.org"
    imdb_id = "tt3720788"
    season = 1
    episode = 1
    
    url = f"{mainUrl}/f/{imdb_id}-{season}x0{episode}"
    headers = {
        "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8",
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36",
    }
    
    try:
        r = requests.get(url, headers=headers, timeout=10)
        print(f"Status Code: {r.status_code}")
        with open("scratch/pelis_403.html", "w", encoding="utf-8") as f:
            f.write(r.text)
        print("Wrote response to scratch/pelis_403.html")
    except Exception as e:
        print("Error:", e)

if __name__ == "__main__":
    test_pelisplus()
