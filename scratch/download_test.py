import urllib.request
import os

urls = {
    "Sora-Regular.ttf": "https://github.com/sora-xor/sora-font/raw/master/fonts/ttf/Sora-Regular.ttf",
    "Sora-Bold.ttf": "https://github.com/sora-xor/sora-font/raw/master/fonts/ttf/Sora-Bold.ttf",
    "Inter-Regular.ttf": "https://github.com/rsms/inter/raw/master/docs/font-files/Inter-Regular.ttf",
    "Inter-Bold.ttf": "https://github.com/rsms/inter/raw/master/docs/font-files/Inter-Bold.ttf"
}

os.makedirs("scratch", exist_ok=True)

for name, url in urls.items():
    dest = f"scratch/{name}"
    try:
        print(f"Downloading {name} from {url}...")
        urllib.request.urlretrieve(url, dest)
        print("Success! Size:", os.path.getsize(dest))
    except Exception as e:
        print(f"Failed to download {name}: {e}")
