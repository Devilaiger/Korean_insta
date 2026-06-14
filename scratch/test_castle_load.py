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
    tracks = first_ep.get("tracks", [])
    print("Available tracks:")
    for t in tracks:
        print(f"  LanguageId: {t.get('languageId')}, Name: {t.get('languageName')}, existIndividualVideo: {t.get('existIndividualVideo')}")
    
    # 3. Call getVideo2 for all tracks and resolutions
    video_url = f"{base_url}/film-api/v2.0.1/movie/getVideo2?clientType=1&packageName=com.external.castle&channel=IndiaA&lang=en-US"
    for track in tracks:
        lang_id = track.get("languageId")
        lang_name = track.get("languageName")
        print(f"\n--- Checking Track: {lang_name} (ID: {lang_id}) ---")
        for res in [3, 2, 1]:
            post_body = {
                "mode": "1",
                "appMarket": "GuanWang",
                "clientType": "1",
                "woolUser": "false",
                "apkSignKey": "ED0955EB04E67A1D9F3305B95454FED485261475",
                "androidVersion": "13",
                "languageId": str(lang_id),
                "movieId": str(movie_id),
                "episodeId": str(episode_id),
                "isNewUser": "true",
                "resolution": str(res),
                "packageName": "com.external.castle"
            }
            r_video = requests.post(video_url, json=post_body, headers=headers)
            dec_video = decrypt_data(r_video.text.strip(), security_key)
            if dec_video:
                video_data = json.loads(dec_video).get("data", {})
                url = video_data.get("videoUrl")
                denied = video_data.get("permissionDenied")
                print(f"  Res {res}: url={url is not None}, denied={denied}")
            else:
                print(f"  Res {res}: failed to decrypt")

if __name__ == "__main__":
    main()
