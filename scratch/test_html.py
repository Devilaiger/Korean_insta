import urllib.request
import ssl

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

domains = [
    "https://allmovieland.cyou",
    "https://allmovieland.cc",
    "https://allmovieland.download",
    "https://allmovieland.me"
]

headers = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'
}

for d in domains:
    url = f"{d}/films/"
    print(f"Testing {url}...")
    try:
        req = urllib.request.Request(url, headers=headers)
        with urllib.request.urlopen(req, context=ctx, timeout=8) as response:
            code = response.getcode()
            body = response.read().decode('utf-8', errors='ignore')
            print(f"-> {url} returned {code}, length {len(body)}")
            # Look for article or standard movie links
            if "article" in body.lower():
                print("   Contains 'article' keyword!")
            if "short-mid" in body.lower():
                print("   Contains 'short-mid' keyword!")
            if len(body) > 200:
                print(f"   Body snippet: {body[:300].strip()}")
    except Exception as e:
        print(f"-> Failed {url} due to {e}")
