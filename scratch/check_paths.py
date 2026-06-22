import requests

urls = [
    "https://dramafilez.jo3.org/static/assets/index-CDXAfQOC.js",
    "https://dramafilez.jo3.org/static/index-CDXAfQOC.js",
    "https://dramafilez.jo3.org/assets/index-CDXAfQOC.js",
    "https://dramafilez.jo3.org/static/CACHE/js/output.d889f83779d3.js",
]

for url in urls:
    r = requests.get(url, headers={
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    })
    print(url, "->", r.status_code)
