import requests

url = "https://a4aedt.movielinkbd.li/getWatch/SVVqRjVIRUlyZGk4TERKeWZzNjlLbnRLMUpnMm1DN0ZhTEhVQjlRZWhGNFUxZjZyY3MzV2pSYlJPY0hPRmZ0L0xmQTJxeTdMRUxwNjcxOFFxRDdpcWVQS0RBdzhoZVkvamVjR3NtVTB0cUVXaUtmcXM5dFZjeEVQWnZVK1MyQlZtSE1YN0dYRGJnaFhGWGJHRjNWd0NZUjRJaGt6aXp3MGk5Ylc3QTdzUGsxUEFzSTRBN1IxMDZXS1JRNTM4bllna2pEaTN2aWk0UTZuZ2lsMW9jWGhlUGJyL3NKeFV1b2ZXN3l2STg3K01lNVhUTzRsalg1V0FWNVJMMVBZYjRnV2p1b2cwN04wTT0="
detail_page = "https://a4aedt.movielinkbd.li/series/0pYFs7wNr3TZnv9XJNX7xGeXvq4f_VKCcVlCGLemUV6PclcVDWBTV8KXPFyJTm0Gmepu0V55mQ"

referers = [
    detail_page,
    "https://a4aedt.movielinkbd.li/",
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
        r = requests.get(url, headers=headers, timeout=15)
        print(f"Status: {r.status_code}")
        print(f"Length: {len(r.text)}")
        if len(r.text) > 100:
            print("Success! First 200 chars:")
            print(r.text[:200])
        else:
            print(f"Content: {r.text}")
    except Exception as e:
        print("Error:", e)
