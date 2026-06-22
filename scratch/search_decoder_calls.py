import re

with open("c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js", "r", encoding="utf-8") as f:
    js = f.read()

# Search for ue(0x... ) or ue(number)
matches = re.finditer(r'\bue\((0x[0-9a-fA-F]+|\d+)\)', js)
print("Calls to ue:")
for m in list(matches)[:30]:
    val = m.group(1)
    if val.startswith("0x"):
        idx = int(val, 16)
    else:
        idx = int(val)
    print(f"  {m.group(0)} -> index in array: {idx - 343}")

# Let's search for where the fetch to /api/v1/info is actually done.
# We know it uses ue(399) or nearby. Let's find ue(399) or ue(0x18f) or ue(0x18F).
# Let's search for ue(399) or ue(0x18f) specifically.
target_calls = ['ue(399)', 'ue(0x18f)', 'ue(0x18F)']
for tc in target_calls:
    pos = js.find(tc)
    if pos != -1:
        print(f"\nFound target call '{tc}' at position {pos}!")
        print("Snippet:")
        print(js[max(0, pos - 200):pos + 500])
