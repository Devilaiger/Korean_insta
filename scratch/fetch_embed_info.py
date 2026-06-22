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

# Fetch play URL WITH trailing slash, disable redirects to see the 302 redirect to embedseek
play_url = f"https://dramafilez.jo3.org/play/?token={token}"
r2 = session.get(play_url, allow_redirects=False)
print("Play URL status:", r2.status_code)
print("Play URL headers:", r2.headers)

location = r2.headers.get("Location")
print("Redirect Location header:", location)

if location and "embedseek.com" in location:
    hash_part = location.split("#")[1]
    video_id = hash_part.split("&")[0]
    print("Extracted Video ID:", video_id)
    
    # Now let's fetch the info from embedseek
    info_url = f"https://dramafilez.embedseek.com/api/v1/info?id={video_id}"
    print(f"Fetching info from: {info_url}")
    # We must set referer or origin header if required
    r3 = session.get(info_url, headers={
        'Referer': 'https://dramafilez.embedseek.com/',
        'Origin': 'https://dramafilez.embedseek.com'
    })
    print("Info status:", r3.status_code)
    print("Info response headers:", r3.headers)
    print("Info response JSON:")
    print(r3.text)
else:
    print("Could not find redirect Location header or hash part")
