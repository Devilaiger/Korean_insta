import requests
import re
import base64

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.jo3.org/'
})

print("1. Fetching main page...")
session.get("https://dramafilez.jo3.org/")

print("2. Fetching stream token...")
r2 = session.get("https://dramafilez.jo3.org/api/stream/2171/0/")
print("Stream API response:", r2.text)
token = r2.json()["token"]

print("3. Fetching play redirect...")
play_url = f"https://dramafilez.jo3.org/play?token={token}"
# We follow redirects but stop before the hash fragment might be lost or check the final URL/history
r3 = session.get(play_url, allow_redirects=True)
print("Final play URL:", r3.url)
print("History:")
for resp in r3.history:
    print(resp.status_code, resp.url, resp.headers.get("location"))

# Let's inspect the text of r3 (the play page) to find the iframe or script that redirects or contains the hash
print("Play page text (first 1000 chars):")
print(r3.text[:1000])

location = None
for resp in r3.history:
    loc = resp.headers.get("location") or resp.headers.get("Location")
    if loc and "embedseek" in loc:
        location = loc
        break
if not location and "embedseek" in r3.url:
    location = r3.url

print("Extracted location:", location)

if location:
    video_id = re.search(r'#([^&]+)', location).group(1)
    print("Video ID:", video_id)
    
    video_api_url = f"https://dramafilez.embedseek.com/api/v1/video?id={video_id}&w=804&h=452&r=dramafilez.jo3.org"
    print("4. Fetching video API...")
    r4 = session.get(video_api_url, headers={
        'Referer': 'https://dramafilez.embedseek.com/',
        'Origin': 'https://dramafilez.embedseek.com'
    })
    print("Video API Status:", r4.status_code)
    encrypted_hex = r4.text.strip()
    print("Encrypted Hex (first 50 chars):", encrypted_hex[:50])
    
    # Decrypt
    from Crypto.Cipher import AES
    key = b"kiemtienmua911ca"
    iv = b"1234567890oiuytr"
    cipher = AES.new(key, AES.MODE_CBC, iv)
    encrypted_bytes = bytes.fromhex(encrypted_hex)
    decrypted_bytes = cipher.decrypt(encrypted_bytes)
    
    # PKCS7 Unpadding
    padding_len = decrypted_bytes[-1]
    if padding_len < 16:
        decrypted_bytes = decrypted_bytes[:-padding_len]
        
    decrypted_text = decrypted_bytes.decode('utf-8')
    print("Decrypted JSON:")
    print(decrypted_text)
