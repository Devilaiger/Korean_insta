import requests

file_url = "https://cnmu88.movielinkbd.li/file/eq895DQ3QdF4PRIRygGoV6Q0w-FeSKH-SomxcP0leiJKGC3whtvwVrR-rA7cxCU7TRpU7g5mZLK5iNpsKOcUlpbHRD9SV9pXURmAjcymg1IH6AgMK5IAgV9SXzLJtmEzIr1d-wgXwDKYOWeULDHKKf5DqUYIs5HK23898-zbLBA"
get_link_url = "https://a4aedt.movielinkbd.li/getLink/aHB5WmF6ODN0MWd6MStXYzYwNVBmTHJkK1g5NEtEbWdaNWVnbS9yQTdXVTZQNWRsYkNJWmFKdWlPY0ZWWGw5NHZRamFKVXV5cDB6aFluOGxiYVNOWDFza2ppQkduYWFuL3oraGN4cU92K1R2L3p1STl1eXVFb0kzT25VK3pVOVlTWHF0clVQUUVRUVg5Ri8vVWFDbkxQb2MrQ3VUOFJ1dU9vTEZoU3c5Vnl3VWJIN0tGSWNtajJycUZxWHp3b3lweTNkZWwxRUlvMmdiT2x6SnBwdjN1TnpsZU8ray9IUXVjVU1BRmxKT1lEMHZMbk9ybUJLci9hS2xxL0pIS1AxR3FwM0Y3K2tPUGpUQ3d6V3BmSGVyWjU0VnJqSlZDUUg3WkxNaS9wd3JNdkE9"

referers = [
    get_link_url,
    "https://cnmu88.movielinkbd.li/getLink/aHB5WmF6ODN0MWd6MStXYzYwNVBmTHJkK1g5NEtEbWdaNWVnbS9yQTdXVTZQNWRsYkNJWmFKdWlPY0ZWWGw5NHZRamFKVXV5cDB6aFluOGxiYVNOWDFza2ppQkduYWFuL3oraGN4cU92K1R2L3p1STl1eXVFb0kzT25VK3pVOVlTWHF0clVQUUVRUVg5Ri8vVWFDbkxQb2MrQ3VUOFJ1dU9vTEZoU3c5Vnl3VWJIN0tGSWNtajJycUZxWHp3b3lweTNkZWwxRUlvMmdiT2x6SnBwdjN1TnpsZU8ray9IUXVjVU1BRmxKT1lEMHZMbk9ybUJLci9hS2xxL0pIS1AxR3FwM0Y3K2tPUGpUQ3d6V3BmSGVyWjU0VnJqSlZDUUg3WkxNaS9wd3JNdkE9", # also with new domain
    "https://cnmu88.movielinkbd.li/",
    None
]

for ref in referers:
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    }
    if ref:
        headers["Referer"] = ref
        
    print(f"\nTrying with Referer: {ref}")
    try:
        r = requests.get(file_url, headers=headers, timeout=15)
        print(f"Status: {r.status_code}")
        print(f"Length: {len(r.text)}")
        if r.status_code == 200:
            print("Success! First 200 chars:")
            print(r.text[:200])
            if "const SRC" in r.text:
                print("Found const SRC!")
        else:
            print(f"Start of response: {r.text[:200]}")
    except Exception as e:
        print("Error:", e)
