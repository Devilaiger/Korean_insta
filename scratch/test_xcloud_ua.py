import requests

url = "https://xcloud.autos/stream_713b90f8a31c486"

user_agents = [
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36",
    "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36",
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/119.0",
    None
]

for ua in user_agents:
    headers = {
        "Referer": "https://xcloud.autos/713b90f8a31c486"
    }
    if ua:
        headers["User-Agent"] = ua
        
    print(f"\nTrying with User-Agent: {ua}")
    try:
        r = requests.get(url, headers=headers, timeout=10)
        print(f"Status: {r.status_code}")
        if r.status_code == 200:
            print(f"Success! Content length: {len(r.text)}")
            if "sources:" in r.text:
                print("Found sources in text!")
        else:
            print(f"Response starts with: {r.text[:150]}")
    except Exception as e:
        print("Error:", e)
