import requests
import re

url = "https://dramafilez.embedseek.com/assets/index-CDXAfQOC.js"
r = requests.get(url, headers={
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
})
print("Status:", r.status_code)
content = r.text
print("JS length:", len(content))

# Save the JS file for local analysis in case it is very big
with open("c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js", "w", encoding="utf-8") as f:
    f.write(content)

# Search for /api/v1/info
matches = [m.start() for m in re.finditer(r'/api/v1/info', content)]
print(f"Occurrences of '/api/v1/info': {len(matches)}")
for idx in matches:
    # Print 500 chars around the match
    start = max(0, idx - 200)
    end = min(len(content), idx + 800)
    print(f"\n--- Snippet around /api/v1/info (idx {idx}) ---")
    print(content[start:end])
