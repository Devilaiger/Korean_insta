import urllib.request
import json
import ssl
import re

domains = ["allmovieland.me", "allmovieland.cc"]

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

class ForcedIPHandler(urllib.request.HTTPHandler, urllib.request.HTTPSHandler):
    def __init__(self, host_map):
        super().__init__()
        self.host_map = host_map

    def https_open(self, req):
        host = req.host
        if host in self.host_map:
            ip = self.host_map[host]
            req.host = ip
            req.add_unredirected_header("Host", host)
        return super().https_open(req)

def resolve_doh(domain):
    url = f"https://cloudflare-dns.com/dns-query?name={domain}&type=A"
    req = urllib.request.Request(url, headers={"Accept": "application/dns-json"})
    try:
        with urllib.request.urlopen(req, timeout=5, context=ctx) as response:
            data = json.loads(response.read().decode())
            answers = data.get("Answer", [])
            ips = [ans["data"] for ans in answers if ans["type"] == 1]
            return ips
    except Exception as e:
        print(f"Resolve failed: {e}")
        return []

for domain in domains:
    print(f"\nTesting {domain}...")
    ips = resolve_doh(domain)
    if not ips:
        continue
    ip = ips[0]
    
    https_handler = urllib.request.HTTPSHandler(context=ctx)
    opener = urllib.request.build_opener(ForcedIPHandler({domain: ip}), https_handler)
    req = urllib.request.Request(f"https://{domain}/", headers={"User-Agent": "Mozilla/5.0"})
    try:
        with opener.open(req, timeout=5) as response:
            html = response.read().decode('utf-8', errors='ignore')
            title_match = re.search(r"<title>(.*?)</title>", html, re.IGNORECASE)
            title = title_match.group(1) if title_match else "No title found"
            print(f"Title: {title}")
            print(f"HTML Snippet: {html[:500]}")
    except Exception as e:
        print(f"Failed: {e}")
