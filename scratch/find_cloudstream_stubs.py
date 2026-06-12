import os

gradle_cache = r"C:\Users\Anurag\.gradle\caches"
matches = []

for root, dirs, files in os.walk(gradle_cache):
    for f in files:
        if "cloudstream" in f.lower() and f.endswith(".jar"):
            matches.append(os.path.join(root, f))

print(f"Found {len(matches)} matches:")
for m in matches[:20]:
    print(m)
