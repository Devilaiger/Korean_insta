import urllib.request
import json
import ssl
import socket

domains = [
    "allmovieland.you",
    "allmovieland.one",
    "allmovieland.fun",
    "allmovieland.me",
    "allmovieland.cc",
    "allmovieland.download"
]

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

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
        print(f"Resolve failed for {domain}: {e}")
        return []

# Custom HTTP handler to connect to a specific IP for a hostname
class ForcedIPHandler(urllib.request.HTTPHandler, urllib.request.HTTPSHandler):
    def __init__(self, host_map):
        super().__init__()
        self.host_map = host_map

    def https_open(self, req):
        host = req.host
        if host in self.host_map:
            ip = self.host_map[host]
            # Replace host in request with IP for connection, but keep Host header
            req.host = ip
            req.add_unredirected_header("Host", host)
        return super().https_open(req)

for domain in domains:
    print(f"\n--- Testing {domain} ---")
    ips = resolve_doh(domain)
    if not ips:
        print("Could not resolve IP via DoH")
        continue
    print(f"Resolved IPs: {ips}")
    
    # Try the first IP
    ip = ips[0]
    # To connect to IP but present SSL SNI, we override how urllib connects
    # We can write a custom opener
    opener = urllib.request.build_opener(ForcedIPHandler({domain: ip}))
    try:
        # We need to bypass hostname validation since we connect to IP
        # In urllib, passing context to build_opener is done via HTTPSHandler
        https_handler = urllib.request.HTTPSHandler(context=ctx)
        opener = urllib.request.build_opener(ForcedIPHandler({domain: ip}), https_handler)
        req = urllib.request.Request(f"https://{domain}/", headers={"User-Agent": "Mozilla/5.0"})
        with opener.open(req, timeout=5) as response:
            print(f"Success! Status: {response.status}")
            print(f"Headers: {dict(response.headers)}")
    except Exception as e:
        print(f"Failed to connect to {domain} via IP {ip}: {e}")
