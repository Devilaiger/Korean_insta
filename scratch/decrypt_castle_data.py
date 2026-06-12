import requests
import base64
from Crypto.Cipher import AES
import json

def derive_key(api_key_b64, suffix):
    api_key_bytes = base64.b64decode(api_key_b64)
    key_material = api_key_bytes + suffix.encode('ascii')
    if len(key_material) < 16:
        key_material += b'\x00' * (16 - len(key_material))
    elif len(key_material) > 16:
        key_material = key_material[:16]
    return key_material

def decrypt(encrypted_b64, key):
    encrypted_data = base64.b64decode(encrypted_b64)
    # IV is the same as key
    cipher = AES.new(key, AES.MODE_CBC, iv=key)
    decrypted = cipher.decrypt(encrypted_data)
    # PKCS7 unpadding
    pad_len = decrypted[-1]
    if pad_len > 0 and pad_len <= 16:
        decrypted = decrypted[:-pad_len]
    return decrypted.decode('utf-8', errors='ignore')

def main():
    # Fetch security key
    sec_url = "https://api.hlowb.com/v0.1/system/getSecurityKey/1?channel=IndiaA&clientType=1&lang=en-US"
    r = requests.get(sec_url)
    sec_key_b64 = r.json()['data']
    print("Security Key B64:", sec_key_b64)
    
    # Fetch homepage encrypted data
    home_url = "https://api.hlowb.com/film-api/v0.1/category/home?channel=IndiaA&clientType=1&clientType=1&lang=en-US&locationId=1001&mode=1&packageName=com.external.castle&page=1&size=17"
    r2 = requests.get(home_url)
    encrypted_b64 = r2.text.strip()
    
    # Try different suffixes
    suffixes = [
        "",
        "castle",
        "Castle",
        "IndiaA",
        "cncverse",
        "CNCVerse",
        "1",
        "GuanWang",
        "com.external.castle",
    ]
    
    # Also check if any string from upstream_strings could be the suffix
    # Let's read the strings
    with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\upstream_strings.txt", "r", encoding="utf-8") as f:
        upstream_strings = f.read().splitlines()
        
    for s in upstream_strings:
        # Suffix must be ASCII and not too long
        if len(s) > 0 and len(s) < 20:
            try:
                s.encode('ascii')
                suffixes.append(s)
            except UnicodeEncodeError:
                pass
                
    suffixes = sorted(list(set(suffixes)))
    print("Trying", len(suffixes), "suffixes...")
    
    for suffix in suffixes:
        key = derive_key(sec_key_b64, suffix)
        try:
            decrypted = decrypt(encrypted_b64, key)
            if '"code"' in decrypted and '"msg"' in decrypted:
                print(f"SUCCESS! Suffix is: {repr(suffix)}")
                print("Decrypted Sample:", decrypted[:400])
                break
        except Exception as e:
            pass
    else:
        print("Failed to find suffix.")

if __name__ == "__main__":
    main()
