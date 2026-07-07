import requests

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://gr4jr4.movielinkbd.li/"
}

url = "https://gr4jr4.movielinkbd.li/file/bIxwjPPD-392950df"
r = requests.get(url, headers=headers, timeout=15)
with open("scratch/file_page.html", "w", encoding="utf-8") as f:
    f.write(r.text)
print("File page HTML successfully dumped to scratch/file_page.html")
