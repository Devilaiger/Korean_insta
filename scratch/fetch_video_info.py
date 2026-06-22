import requests
import re
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes
from cryptography.hazmat.backends import default_backend

# AES configuration
key = b"kiemtienmua911ca"
iv = b"1234567890oiuytr"

session = requests.Session()
session.headers.update({
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
    'Referer': 'https://dramafilez.embedseek.com/',
    'Origin': 'https://dramafilez.embedseek.com'
})

url = "https://dramafilez.embedseek.com/api/v1/video?id=j56ij&w=804&h=452&r=dramafilez.jo3.org"
print("Fetching from:", url)

try:
    r = session.get(url)
    print("Status code:", r.status_code)
    encrypted_hex = r.text
    print("Encrypted Hex length:", len(encrypted_hex))
    
    # Decrypt
    ciphertext = bytes.fromhex(encrypted_hex)
    cipher = Cipher(algorithms.AES(key), modes.CBC(iv), backend=default_backend())
    decryptor = cipher.decryptor()
    decrypted_bytes = decryptor.update(ciphertext) + decryptor.finalize()
    
    # Remove PKCS7 padding
    padding_len = decrypted_bytes[-1]
    if padding_len < 16:
        decrypted_bytes = decrypted_bytes[:-padding_len]
        
    decrypted_str = decrypted_bytes.decode('utf-8')
    print("\nDECRYPTED VIDEO METADATA JSON:")
    print(decrypted_str)
except Exception as e:
    print("Error:", e)
