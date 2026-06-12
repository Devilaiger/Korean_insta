import requests

def fetch():
    url = "https://raw.githubusercontent.com/NivinCNC/CNCVerse-Cloud-Stream-Extension/master/CastleTvProvider/src/main/kotlin/com/cncverse/CastleTvProvider.kt"
    r = requests.get(url)
    print("Status code:", r.status_code)
    print("Length of content:", len(r.text))
    lines = r.text.splitlines()
    print("Number of lines:", len(lines))
    print("Last 10 lines of fetched file:")
    for line in lines[-10:]:
        print(line)

if __name__ == "__main__":
    fetch()
