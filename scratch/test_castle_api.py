import requests

def test_api():
    url = "https://api.hlowb.com/film-api/v0.1/category/home?channel=IndiaA&clientType=1&clientType=1&lang=en-US&locationId=1001&mode=1&packageName=com.external.castle&page=1&size=17"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
    }
    try:
        r = requests.get(url, headers=headers, timeout=10)
        print("Status Code:", r.status_code)
        print("Response Text starts with:", r.text[:200])
    except Exception as e:
        print("Error:", e)

if __name__ == "__main__":
    test_api()
