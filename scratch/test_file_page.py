import requests

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://a4aedt.movielinkbd.li/"
}

# The URL with token from the browser subagent step
url = "https://a4aedt.movielinkbd.li/file/UQ6B3_a2FJQ6tdSCWUQ-657mzBnbrEv4HgLOnmDvgUodQV1JsgJJQ9H353TFKLpRJbvqvLP57jxQlZU2zmSfCD0e96RX2aou0LxX9EsvZnokIFuCEQVTdCttnmkNipmmNzVz2x-UaW9_hFhn0bUmzJnW9Ikoiy5W-s1WTeHxd0g?token=Kcro9F3-lQDLRu2OQct-TuGO1wKantwf252KiL-TzNZz4okwh2yCcvwTQ9CQst01"

print(f"Fetching: {url}")
try:
    r = requests.get(url, headers=headers, timeout=15)
    print(f"Status: {r.status_code}")
    print(f"Final URL: {r.url}")
    print(f"Length: {len(r.text)}")
    print(r.text[:500])
except Exception as e:
    print("Error:", e)
