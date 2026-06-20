import urllib.request
import json

try:
    url = "https://api.github.com/repos/google/fonts/contents/ofl/inter"
    req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
    with urllib.request.urlopen(req) as response:
        data = json.loads(response.read().decode())
        for item in data:
            print(item['name'], item['type'])
            if item['name'] == 'static' and item['type'] == 'dir':
                print("--- static directory contents ---")
                static_url = item['_links']['self']
                static_req = urllib.request.Request(static_url, headers={'User-Agent': 'Mozilla/5.0'})
                with urllib.request.urlopen(static_req) as static_resp:
                    static_data = json.loads(static_resp.read().decode())
                    for s_item in static_data:
                        print("  ", s_item['name'])
except Exception as e:
    print("Error:", e)
