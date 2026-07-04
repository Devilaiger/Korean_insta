import os

local_icon = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\AllMovieLandProvider\icon.png"
download_icon = r"C:\Users\Anurag\Downloads\Server_for_Korean_insta1-master\Server_for_Korean_insta1-master\AllMovieLandProvider\icon.png"

local_exists = os.path.exists(local_icon)
download_exists = os.path.exists(download_icon)

print(f"Local icon exists: {local_exists}")
print(f"Downloaded icon exists: {download_exists}")

if local_exists and download_exists:
    local_size = os.path.getsize(local_icon)
    download_size = os.path.getsize(download_icon)
    print(f"Local size: {local_size} bytes")
    print(f"Downloaded size: {download_size} bytes")
    
    with open(local_icon, 'rb') as f1, open(download_icon, 'rb') as f2:
        match = (f1.read() == f2.read())
    print(f"Content match: {match}")
