import requests
import re
import sys

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

headers = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'
}

def test_redirect(visit_main_first):
    print(f"\n--- Testing with visit_main_first={visit_main_first} ---")
    session = requests.Session()
    session.headers.update(headers)
    
    if visit_main_first:
        print("Visiting main page first...")
        session.get("https://dramafilez.jo3.org/")
        
    print("Getting token...")
    # Using a known active stream ID (Episode 1 of Husbands in Action or Queen of Tears)
    # Let's call the stream API
    r_token = session.get("https://dramafilez.jo3.org/api/stream/2171/0/", headers={'Referer': 'https://dramafilez.jo3.org/watch/husbands-in-action/1/'})
    if r_token.status_code != 200:
        print("Failed to get token:", r_token.status_code)
        return
    token = r_token.json().get("token")
    print("Retrieved token:", token)
    
    # Let's request the play redirect
    play_url = f"https://dramafilez.jo3.org/play?token={token}"
    
    # Request 1
    print("Requesting play URL (Attempt 1)...")
    r1 = session.get(play_url, allow_redirects=True)
    print("Result 1 URL:", r1.url)
    print("History 1:")
    for resp in r1.history:
        print(f"  {resp.status_code} {resp.url} -> {resp.headers.get('location')}")
        
    # Request 2 (using same token or another token?)
    # Let's request the play URL again with the same session
    print("Requesting play URL (Attempt 2, same session)...")
    r2 = session.get(play_url, allow_redirects=True)
    print("Result 2 URL:", r2.url)
    print("History 2:")
    for resp in r2.history:
        print(f"  {resp.status_code} {resp.url} -> {resp.headers.get('location')}")

if __name__ == "__main__":
    test_redirect(visit_main_first=False)
    test_redirect(visit_main_first=True)
