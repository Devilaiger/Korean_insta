import requests

def download():
    url = "https://raw.githubusercontent.com/NivinCNC/CNCVerse-Cloud-Stream-Extension/master/CastleTvProvider/src/main/kotlin/com/cncverse/CastleTvProvider.kt"
    r = requests.get(url)
    if r.status_code == 200:
        with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\CastleTvProvider_upstream.kt", "w", encoding="utf-8") as f:
            f.write(r.text)
        print("Success! Downloaded to scratch/CastleTvProvider_upstream.kt")
    else:
        print("Failed to download. Status:", r.status_code)

if __name__ == "__main__":
    download()
