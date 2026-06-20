import urllib.request
import os

font_dir = "app/src/main/res/font"
os.makedirs(font_dir, exist_ok=True)

# Sora URLs
sora_regular_url = "https://github.com/sora-xor/sora-font/raw/master/fonts/ttf/Sora-Regular.ttf"
sora_bold_url = "https://github.com/sora-xor/sora-font/raw/master/fonts/ttf/Sora-Bold.ttf"

# Inter candidate lists
inter_regular_candidates = [
    "https://unpkg.com/@fontsource/inter/files/inter-latin-400-normal.ttf",
    "https://github.com/google/fonts/raw/main/ofl/inter/Inter%5Bopsz%2Cwght%5D.ttf"
]

inter_bold_candidates = [
    "https://unpkg.com/@fontsource/inter/files/inter-latin-700-normal.ttf",
    "https://github.com/google/fonts/raw/main/ofl/inter/Inter%5Bopsz%2Cwght%5D.ttf"
]

def download_file(url, dest):
    try:
        print(f"Downloading {url} to {dest}...")
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req) as response:
            with open(dest, 'wb') as f:
                f.write(response.read())
        if os.path.exists(dest) and os.path.getsize(dest) > 1000:
            print(f"Successfully downloaded {dest} ({os.path.getsize(dest)} bytes)")
            return True
    except Exception as e:
        print(f"Failed to download from {url}: {e}")
    if os.path.exists(dest):
        os.remove(dest)
    return False

# Download Sora
download_file(sora_regular_url, os.path.join(font_dir, "sora_regular.ttf"))
download_file(sora_bold_url, os.path.join(font_dir, "sora_bold.ttf"))

# Download Inter Regular
for url in inter_regular_candidates:
    if download_file(url, os.path.join(font_dir, "inter_regular.ttf")):
        break

# Download Inter Bold
for url in inter_bold_candidates:
    if download_file(url, os.path.join(font_dir, "inter_bold.ttf")):
        break
