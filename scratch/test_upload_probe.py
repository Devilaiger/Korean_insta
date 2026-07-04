import requests
import json

vidara_key = "4e870d9fd616536d96d2a7066bd45c56b73bcffa043010617c527e5dad139be6"
goodstream_key = "6775rdmepapr02pczxdo"

vidara_domains = ["https://vidaraa.cc", "https://vidara.to", "https://vidara.so", "https://vidara.co"]
goodstream_domains = ["https://goodstream.one", "https://goodstream.uno", "https://goodstream.to", "https://goodstream.co"]

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
}

print("=== Probing Vidara API Server Endpoints ===")
for domain in vidara_domains:
    url = f"{domain}/api/upload/server?key={vidara_key}"
    try:
        r = requests.get(url, headers=headers, timeout=10)
        print(f"Vidara {domain}: HTTP {r.status_code}")
        if r.status_code == 200:
            print("  Response:", r.text)
        else:
            print("  Headers:", dict(r.headers))
    except Exception as e:
        print(f"Vidara {domain}: Failed - {e}")

print("\n=== Probing GoodStream API Server Endpoints ===")
for domain in goodstream_domains:
    url = f"{domain}/api/upload/server?key={goodstream_key}"
    try:
        r = requests.get(url, headers=headers, timeout=10)
        print(f"GoodStream {domain}: HTTP {r.status_code}")
        if r.status_code == 200:
            print("  Response:", r.text)
        else:
            print("  Headers:", dict(r.headers))
    except Exception as e:
        print(f"GoodStream {domain}: Failed - {e}")
