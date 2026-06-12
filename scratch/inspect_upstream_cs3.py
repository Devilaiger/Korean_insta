import requests
import zipfile
import io
import json

def main():
    url = "https://raw.githubusercontent.com/NivinCNC/CNCVerse-Cloud-Stream-Extension/builds/CastleTvProvider.cs3"
    print("Downloading:", url)
    r = requests.get(url)
    if r.status_code == 200:
        z = zipfile.ZipFile(io.BytesIO(r.content))
        print("Files in CS3:")
        for name in z.namelist():
            print(f"  - {name}")
        
        # Read manifest
        if "manifest.json" in z.namelist():
            manifest = json.loads(z.read("manifest.json").decode('utf-8'))
            print("Manifest:")
            print(json.dumps(manifest, indent=4))
    else:
        print("Failed to download, status code:", r.status_code)

if __name__ == "__main__":
    main()
