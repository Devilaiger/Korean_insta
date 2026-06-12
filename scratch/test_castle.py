import requests
import base64
import json
from Crypto.Cipher import AES
from Crypto.Util.Padding import unpad

def decrypt_data(encrypted_b64, api_key_b64, suffix="T!BgJB"):
    try:
        # Base64 decode key and data
        api_key_bytes = base64.b64decode(api_key_b64)
        encrypted_data = base64.b64decode(encrypted_b64)
        
        # Derive key: apiKeyBytes + suffix
        key_material = api_key_bytes + suffix.encode('ascii')
        
        # Ensure 16 bytes key/iv
        if len(key_material) < 16:
            aes_key = key_material + b'\x00' * (16 - len(key_material))
        else:
            aes_key = key_material[:16]
            
        iv = aes_key
        
        # Decrypt using AES-128-CBC
        cipher = AES.new(aes_key, AES.MODE_CBC, iv)
        decrypted = cipher.decrypt(encrypted_data)
        decrypted = unpad(decrypted, 16)
        return decrypted.decode('utf-8')
    except Exception as e:
        print(f"Decryption error: {e}")
        return None

def main():
    base_url = "https://api.hlowb.com"
    
    # 1. Get Security Key
    key_url = f"{base_url}/v0.1/system/getSecurityKey/1?channel=IndiaA&clientType=1&lang=en-US"
    print(f"Getting security key from: {key_url}")
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
    }
    r = requests.get(key_url, headers=headers)
    print(f"Status: {r.status_code}")
    print(f"Response: {r.text}")
    
    try:
        security_key = r.json().get("data")
    except Exception as e:
        print(f"Failed to parse key json: {e}")
        return
        
    if not security_key:
        print("No security key found.")
        return
        
    # 2. Perform Search
    query = "Teach You a Lesson"
    import urllib.parse
    encoded_query = urllib.parse.quote(query)
    search_url = f"{base_url}/film-api/v1.1.0/movie/searchByKeyword?channel=IndiaA&clientType=1&clientType=1&keyword={encoded_query}&lang=en-US&mode=1&packageName=com.external.castle&page=1&size=30"
    print(f"\nSearching from: {search_url}")
    
    r_search = requests.get(search_url, headers=headers)
    print(f"Status: {r_search.status_code}")
    raw_data = r_search.text
    print(f"Raw Response Length: {len(raw_data)}")
    
    if len(raw_data) < 200:
        print(f"Raw Response snippet: {raw_data}")
        
    decrypted = decrypt_data(raw_data, security_key)
    if decrypted:
        print("\nDecrypted Search Response:")
        try:
            parsed = json.loads(decrypted)
            print(json.dumps(parsed, indent=2)[:1000])
        except Exception:
            print(decrypted[:1000])
    else:
        print("Decryption failed!")

if __name__ == "__main__":
    main()
