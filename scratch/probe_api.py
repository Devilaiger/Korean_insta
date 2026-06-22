import requests

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/'
})

# Get token first
r = session.get("https://dramafilez.jo3.org/api/stream/2171/0/")
if r.status_code != 200:
    print("Failed to get token")
    exit()

token = r.json().get("token")
print(f"Obtained token: {token}")

endpoints = [
    f"https://dramafilez.jo3.org/api/stream/?token={token}",
    f"https://dramafilez.jo3.org/api/stream/{token}",
    f"https://dramafilez.jo3.org/api/play?token={token}",
    f"https://dramafilez.jo3.org/api/play/{token}",
    f"https://dramafilez.jo3.org/api/video?token={token}",
    f"https://dramafilez.jo3.org/api/video/{token}",
    f"https://dramafilez.jo3.org/api/source?token={token}",
    f"https://dramafilez.jo3.org/api/source/{token}",
    f"https://dramafilez.jo3.org/api/get-stream?token={token}",
    f"https://dramafilez.jo3.org/api/stream-link?token={token}",
    f"https://dramafilez.jo3.org/play/video?token={token}",
    f"https://dramafilez.jo3.org/play/stream?token={token}",
    f"https://dramafilez.jo3.org/play/m3u8?token={token}",
]

for url in endpoints:
    res = session.get(url)
    print(f"GET {url} -> Status: {res.status_code}")
    if res.status_code == 200:
        print("Response:", res.text[:200])

# Let's also try POST requests if GET fails
print("\nTrying POST requests:")
for url in endpoints:
    # remove token from query parameters and put in post body or headers
    post_url = url.split("?")[0]
    res = session.post(post_url, json={"token": token})
    if res.status_code == 200:
        print(f"POST {post_url} with JSON token -> Status: {res.status_code}")
        print("Response:", res.text[:200])
        
    res2 = session.post(post_url, data={"token": token})
    if res2.status_code == 200:
        print(f"POST {post_url} with Form token -> Status: {res2.status_code}")
        print("Response:", res2.text[:200])
