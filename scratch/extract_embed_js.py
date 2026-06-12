import requests

def main():
    url = "https://goodstream.one/embed-8lxi680d3r3j.html"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Referer": "https://sometv127.top/"
    }
    try:
        resp = requests.get(url, headers=headers, timeout=15)
        print(f"Status: {resp.status_code}")
        with open("scratch/embed.html", "w", encoding="utf-8") as f:
            f.write(resp.text)
        print("Wrote to scratch/embed.html")
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
