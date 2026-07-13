import os

search_paths = [
    r"c:\Users\Anurag",
    r"C:\Program Files",
    r"C:\Program Files (x86)"
]

print("Searching for decompiler tools...")
found = []
for base in search_paths:
    if not os.path.exists(base):
        continue
    for root, dirs, files in os.walk(base):
        # limit search depth to prevent excessive execution time
        depth = root.replace(base, "").count(os.sep)
        if depth > 4:
            dirs.clear() # don't recurse deeper
            continue
        for f in files:
            if "jadx" in f.lower() or "cfr" in f.lower() or "decompiler" in f.lower():
                path = os.path.join(root, f)
                print(f"Found match: {path}")
                found.append(path)

print(f"Search complete. Found {len(found)} matches.")
