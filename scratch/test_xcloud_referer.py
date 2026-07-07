import requests

get_link_url = "https://a4aedt.movielinkbd.li/getLink/aWJpb3lERkx4TWJvTkVxSzhCMWRzS3RkS3pmYmhFcER1ZG1yWmhxVG5yc3hZQjVHamdES0VTYjhCdGZxY1p4TUpmOXBsckUxWGV0MGtld3VCdjNTbG5iaHpHa0o3OVdKYTRzRWFHMmlSbU5SUUptTzMreVBscFEweDR0bFE0cFhFVW5SeVU1TWp4alRpWG01VGJuRUZ6TENNT2p1dDlGeXZRdlROa1dKcFZzWEQ4U1Z5WGdPZkg1c0QvZVdLajFocm9CZktsLzlwb2FmZHlDajBOaFVmNlB3QkNDVDNGb0ZDdjNURHdIUXB1aVcydHd6MnhmNmx1cElFMytBbGZLRUNhTHFwL2hEZVpYTEtBKytJa0dTMnY5YmplckNjanlKNm9WQ2dXdlp5a1U9"
xcloud_url = "https://mlbd.xcloud.asia/713b90f8a31c486"

referers = [
    get_link_url,
    "https://a4aedt.movielinkbd.li/",
    "https://movielinkbd.one/",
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
        r = requests.get(xcloud_url, headers=headers, allow_redirects=True, timeout=15)
        print(f"Final URL: {r.url}")
        print(f"Status code: {r.status_code}")
        if r.status_code == 200:
            print(f"Success! Content length: {len(r.text)}")
            if "const SRC" in r.text:
                print("Found const SRC in response!")
            else:
                print("const SRC not found, first 300 chars:")
                print(r.text[:300])
    except Exception as e:
        print(f"Error: {e}")
