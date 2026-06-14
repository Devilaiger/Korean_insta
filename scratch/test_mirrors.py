import requests

domains = [
    "rezka.ag",
    "hdrezka.me",
    "hdrezka.co",
    "hdrezka.sh",
    "hdrezka.ac",
    "hdrezka.ag",
    "hdrezka.org",
    "rezka.me",
    "hdrezka.tv"
]

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
}

print("Testing HDRezka domains:")
for domain in domains:
    url = f"https://{domain}/"
    try:
        r = requests.get(url, headers=headers, timeout=5)
        print(f"  {domain} -> SUCCESS (Code: {r.status_code})")
    except Exception as e:
        # Get simplified error message
        err_msg = str(e)
        if "ConnectionResetError" in err_msg or "10054" in err_msg:
            err_msg = "Connection Reset (Blocked)"
        elif "Timeout" in err_msg or "timeout" in err_msg.lower():
            err_msg = "Timeout"
        else:
            err_msg = err_msg.split(":")[-1].strip()
        print(f"  {domain} -> FAILED ({err_msg})")
