import sys
import requests

sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Accept": "application/json"
}

def test_kisskh_countries():
    # We will test country IDs from 1 to 15
    for c_id in range(1, 16):
        url = f"https://kisskh.id/api/DramaList/List?page=1&type=0&sub=0&country={c_id}&status=0&order=1"
        try:
            resp = requests.get(url, headers=HEADERS, timeout=10).json()
            dramas = resp.get("data", [])
            if dramas:
                # Get details of the first drama to see its country field
                first_drama = dramas[0]
                drama_id = first_drama.get("id")
                detail_url = f"https://kisskh.id/api/DramaList/Drama/{drama_id}?isq=false"
                detail_resp = requests.get(detail_url, headers=HEADERS, timeout=10).json()
                country = detail_resp.get("country", "Unknown")
                print(f"Country ID {c_id} -> drama count: {len(dramas)}, sample country: '{country}', title: '{first_drama.get('title')}'")
            else:
                print(f"Country ID {c_id} -> empty")
        except Exception as e:
            print(f"Country ID {c_id} -> error: {e}")

if __name__ == "__main__":
    test_kisskh_countries()
