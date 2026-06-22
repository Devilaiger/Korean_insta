import requests
import json

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.embedseek.com/',
    'Origin': 'https://dramafilez.embedseek.com'
})

# Use a hardcoded cf url from our test run
cf_url = "https://slt.valentraxgroup.space/v4/pq/j56ij/cf-master.1781958283.txt"
print("Fetching cf master m3u8:", cf_url)
r = session.get(cf_url)
print("Status code:", r.status_code)
print("Content (first 1500 chars):")
with open("scratch/m3u8_output.txt", "w", encoding="utf-8") as f:
    f.write("=== MASTER M3U8 ===\n")
    f.write(r.text)
    
    # If there is another redirect or nested links, let's look at them
    for line in r.text.splitlines():
        if line.strip() and not line.startswith('#'):
            import urllib.parse
            sub_url = urllib.parse.urljoin(cf_url, line.strip())
            f.write(f"\n\n=== SUB M3U8 ({sub_url}) ===\n")
            r_sub = session.get(sub_url)
            f.write(r_sub.text)
            break
print("Done writing to scratch/m3u8_output.txt")
