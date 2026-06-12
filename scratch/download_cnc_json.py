import requests
import json

def main():
    url = "https://raw.githubusercontent.com/NivinCNC/CNCVerse-Cloud-Stream-Extension/builds/plugins.json"
    r = requests.get(url)
    if r.status_code == 200:
        data = r.json()
        print("Data Type:", type(data))
        if isinstance(data, list):
            for item in data:
                if "castle" in item.get("name", "").lower():
                    print(json.dumps(item, indent=4))
        elif isinstance(data, dict):
            for k, v in data.items():
                if "castle" in k.lower():
                    print(k, v)
    else:
        print("Failed to download, status code:", r.status_code)

if __name__ == "__main__":
    main()
