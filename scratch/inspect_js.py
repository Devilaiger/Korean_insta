import requests
import re

url = "https://dramafilez.jo3.org/static/CACHE/js/output.d889f83779d3.js"
r = requests.get(url, headers={
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
})

print("Status:", r.status_code)
content = r.text

print("Length of JS:", len(content))

# Look for patterns like /api/ or fetch or stream
matches = re.findall(r'/[a-zA-Z0-9_\-]+/[a-zA-Z0-9_\-/]+', content)
api_matches = [m for m in matches if 'api' in m or 'stream' in m or 'play' in m or 'watch' in m]
print("Found interesting path patterns:")
for m in sorted(list(set(api_matches)))[:30]:
    print("  ", m)

# Let's search for loadStream function or similar since we saw it in HTML
print("\nSearching for loadStream or stream in JS:")
lines = content.split('\n')
for i, line in enumerate(lines):
    if 'loadStream' in line or 'stream' in line or 'token' in line:
        print(f"Line {i+1} (first 200 chars): {line[:200]}")
