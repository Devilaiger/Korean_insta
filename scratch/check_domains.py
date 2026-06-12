import requests

urls = [
    "https://www.google.com",
    "https://adsflw.xyz/categories.txt",
    "https://playztv2828.store/categories.txt",
    "https://matkeritnagurorxbxb.store/categories.txt",
    "https://yourmanc.shop/categories.txt",
]

for url in urls:
    try:
        resp = requests.get(url, timeout=5)
        print(f"{url}: {resp.status_code}")
    except Exception as e:
        print(f"{url}: Failed - {e}")
