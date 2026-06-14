import requests
import base64
import json
from Crypto.Cipher import AES
from Crypto.Util.Padding import unpad
import sys

def decrypt_data(encrypted_b64, api_key_b64, suffix="T!BgJB"):
    try:
        api_key_bytes = base64.b64decode(api_key_b64)
        encrypted_data = base64.b64decode(encrypted_b64)
        key_material = api_key_bytes + suffix.encode('ascii')
        if len(key_material) < 16:
            aes_key = key_material + b'\x00' * (16 - len(key_material))
        else:
            aes_key = key_material[:16]
        iv = aes_key
        cipher = AES.new(aes_key, AES.MODE_CBC, iv)
        decrypted = cipher.decrypt(encrypted_data)
        decrypted = unpad(decrypted, 16)
        return decrypted.decode('utf-8')
    except Exception as e:
        print(f"Decryption error: {e}")
        return None

def main():
    base_url = "https://api.hlowb.com"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
    }
    
    # 1. Get Security Key
    key_url = f"{base_url}/v0.1/system/getSecurityKey/1?channel=IndiaA&clientType=1&lang=en-US"
    r = requests.get(key_url, headers=headers)
    security_key = r.json().get("data")
    print(f"Security Key: {security_key}")
    
    # 2. Get Details for a movie
    movie_id = "9846628821739484" # ID from search results
    details_url = f"{base_url}/film-api/v1.9.9/movie?channel=IndiaA&clientType=1&clientType=1&lang=en-US&movieId={movie_id}&packageName=com.external.castle"
    print(f"Fetching details from: {details_url}")
    r_details = requests.get(details_url, headers=headers)
    
    decrypted_details = decrypt_data(r_details.text.strip(), security_key)
    if not decrypted_details:
        print("Failed to decrypt details!")
        return
        
    details_json = json.loads(decrypted_details)
    print("Decrypted details successfully.")
    
    episodes = details_json.get("data", {}).get("episodes", [])
    if not episodes:
        print("No episodes found in details!")
        return
        
    first_ep = episodes[0]
    episode_id = first_ep.get("id")
    print(f"First episode ID: {episode_id}, Title: {first_ep.get('title')}")
    
    # 3. Call getVideo2
    video_url = f"{base_url}/film-api/v2.0.1/movie/getVideo2?clientType=1&packageName=com.external.castle&channel=IndiaA&lang=en-US"
    post_body = {
        "mode": "1",
        "appMarket": "GuanWang",
        "clientType": "1",
        "woolUser": "false",
        "apkSignKey": "ED0955EB04E67A1D9F3305B95454FED485261475",
        "androidVersion": "13",
        "movieId": str(movie_id),
        "episodeId": str(episode_id),
        "isNewUser": "true",
        "resolution": "2",
        "packageName": "com.external.castle"
    }
    
    print(f"Posting to: {video_url}")
    print(f"Body: {json.dumps(post_body)}")
    
    r_video = requests.post(video_url, json=post_body, headers=headers)
    print(f"getVideo2 response status: {r_video.status_code}")
    print(f"getVideo2 response text length: {len(r_video.text)}")
    
    decrypted_video = decrypt_data(r_video.text.strip(), security_key)
    if not decrypted_video:
        print("Failed to decrypt getVideo2 response!")
        return
        
    print("Decrypted getVideo2 response:")
    print(decrypted_video)

if __name__ == "__main__":
    main()
