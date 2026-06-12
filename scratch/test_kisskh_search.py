import sys
import requests

sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Accept": "application/json"
}

def search_and_get_details(query):
    url = f"https://kisskh.id/api/DramaList/Search?q={query}&type=0"
    try:
        resp = requests.get(url, headers=HEADERS, timeout=10).json()
        for item in resp[:3]:
            title = item.get("title")
            drama_id = item.get("id")
            detail_url = f"https://kisskh.id/api/DramaList/Drama/{drama_id}?isq=false"
            detail = requests.get(detail_url, headers=HEADERS, timeout=10).json()
            print(f"Title: '{title}' -> Country: '{detail.get('country')}'")
    except Exception as e:
        print(f"Error searching '{query}': {e}")

def main():
    queries = ["2gether", "Alice in Borderland", "Someday or One Day", "Private Bodyguard"]
    for q in queries:
        search_and_get_details(q)

if __name__ == "__main__":
    main()
