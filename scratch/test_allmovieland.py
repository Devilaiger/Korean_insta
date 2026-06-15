import urllib.request
import urllib.error
import ssl

domains = [
    "https://allmovieland.you",
    "https://allmovieland.cyou",
    "https://allmovieland.fun",
    "https://allmovieland.io",
    "https://allmovieland.one",
    "https://allmovieland.link",
    "https://allmovieland.co",
    "https://allmovieland.info",
    "https://allmovieland.cc",
    "https://allmovieland.download",
    "https://allmovieland.me"
]

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

headers = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7',
    'Accept-Language': 'en-US,en;q=0.9',
    'Accept-Encoding': 'identity',
    'Connection': 'keep-alive',
    'Upgrade-Insecure-Requests': '1'
}

for domain in domains:
    print(f"Testing {domain}...")
    try:
        req = urllib.request.Request(domain, headers=headers)
        with urllib.request.urlopen(req, context=ctx, timeout=7) as response:
            status = response.getcode()
            body = response.read()
            print(f"-> SUCCESS: {domain} returned status {status}, length {len(body)}")
            if len(body) > 100:
                print(f"   Body snippet: {body[:200].decode('utf-8', errors='ignore').strip()}")
    except urllib.error.HTTPError as e:
        print(f"-> HTTP Error {e.code}: {domain}")
    except Exception as e:
        print(f"-> Failed: {domain} due to {e}")
