import re

with open("c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js", "r", encoding="utf-8") as f:
    js = f.read()

# Let's search for cryptographic terms
keywords = ['AES', 'decrypt', 'cipher', 'CryptoJS', 'rc4', 'PBKDF2', 'mode', 'padding']
for kw in keywords:
    matches = [m.start() for m in re.finditer(kw, js, re.IGNORECASE)]
    print(f"Keyword '{kw}' matches count: {len(matches)}")
    for m in matches[:5]:
        start = max(0, m - 100)
        end = min(len(js), m + 200)
        print(f"  Match at {m}: {js[start:end]!r}")
