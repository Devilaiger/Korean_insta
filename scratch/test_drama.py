import requests

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/'
})

# Let's get the main page first to see if any cookies are set
print("Fetching main page...")
r1 = session.get("https://dramafilez.jo3.org/")
print("Main page status:", r1.status_code)
print("Main page cookies:", session.cookies.get_dict())

# Let's call the stream API to get a fresh token
print("Calling stream API...")
r2 = session.get("https://dramafilez.jo3.org/api/stream/2171/0/")
print("Stream API status:", r2.status_code)
print("Stream API response:", r2.text)

if r2.status_code == 200:
    try:
        data = r2.json()
        token = data.get("token")
        if token:
            print("Fetching play URL with token...")
            play_url = f"https://dramafilez.jo3.org/play?token={token}"
            r3 = session.get(play_url)
            print("Play URL status:", r3.status_code)
            print("Play URL response headers:", r3.headers)
            print("Play URL cookies:", session.cookies.get_dict())
            
            # Let's check if the index js is there
            # We'll search for the script tag in r3.text
            import re
            js_match = re.search(r'src="(/assets/index-[^"]+\.js)"', r3.text)
            if js_match:
                js_url = "https://dramafilez.jo3.org" + js_match.group(1)
                print("Found JS URL:", js_url)
                r4 = session.get(js_url)
                print("JS URL status:", r4.status_code)
                if r4.status_code == 200:
                    print("JS size:", len(r4.text))
                    # Let's search for any interesting endpoints inside the JS
                    urls = re.findall(r'https?://[^\s"\']+', r4.text)
                    print("URLs found in JS (first 10):", urls[:10])
                    # Look for stream / video / m3u8 / play / key / api
                    keywords = ['api', 'stream', 'play', 'm3u8', 'video', 'post']
                    for kw in keywords:
                        matches = [line for line in r4.text.split(';') if kw in line]
                        print(f"JS occurrences containing '{kw}': {len(matches)}")
            else:
                print("Could not find script tag in play page")
    except Exception as e:
        print("Error:", e)
