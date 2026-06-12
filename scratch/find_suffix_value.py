import re

with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\upstream_strings.txt", "r", encoding="utf-8") as f:
    strings = f.read().splitlines()

# We look for alphanumeric strings of length 5-30, no slashes, no dots, no brackets, etc.
pattern = re.compile(r"^[A-Za-z0-9_\-]+$")
candidates = []
for s in strings:
    if len(s) >= 4 and len(s) <= 32:
        if pattern.match(s):
            candidates.append(s)

print("Alphanumeric strings in upstream dex:")
for c in sorted(list(set(candidates))):
    print(c)
