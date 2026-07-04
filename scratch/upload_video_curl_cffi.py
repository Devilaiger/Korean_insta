import os
import sys
import time
from curl_cffi import requests
from curl_cffi import CurlMime

# Reconfigure stdout/stderr to use UTF-8
sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

# Paths and Keys
TEST_VIDEO = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\test\720p.realcugan.mkv"
VIDARA_KEY = "4e870d9fd616536d96d2a7066bd45c56b73bcffa043010617c527e5dad139be6"
GOODSTREAM_KEY = "6775rdmepapr02pczxdo"

if not os.path.exists(TEST_VIDEO):
    print(f"Error: Test video not found at {TEST_VIDEO}")
    sys.exit(1)

print(f"Found test video of size {os.path.getsize(TEST_VIDEO)} bytes.")

# Function to upload to Vidara
def upload_to_vidara():
    print("\n--- [Vidara Upload] ---")
    server_url = f"https://api.vidara.so/v1/upload/server?api_key={VIDARA_KEY}"
    
    # Retry logic for getting upload server
    upload_server = None
    for attempt in range(1, 4):
        try:
            print(f"Getting Vidara upload server (attempt {attempt})...")
            r = requests.get(server_url, impersonate="chrome", timeout=15)
            if r.status_code == 200:
                data = r.json()
                if data.get("status") == 200 and data.get("result"):
                    upload_server = data["result"]["upload_server"]
                    break
            print(f"Server response: {r.status_code} - {r.text}")
        except Exception as e:
            print(f"Error on attempt {attempt}: {e}")
        time.sleep(2)
        
    if not upload_server:
        print("Failed to get Vidara upload server.")
        return None
        
    print(f"Vidara Upload Server: {upload_server}")
    
    # Upload file using CurlMime
    print("Uploading file to Vidara...")
    mp = CurlMime()
    try:
        mp.addpart(
            name="file",
            content_type="video/x-matroska",
            filename="720p.realcugan.mkv",
            local_path=TEST_VIDEO
        )
        upload_url = f"{upload_server}?api_key={VIDARA_KEY}&key={VIDARA_KEY}"
        
        # 5-minute timeout for upload
        r_upload = requests.post(upload_url, multipart=mp, impersonate="chrome", timeout=300)
        print(f"Upload Status Code: {r_upload.status_code}")
        print(f"Upload Response: {r_upload.text}")
        
        res_data = r_upload.json()
        if res_data.get("status") == 200 and res_data.get("result"):
            filecode = res_data["result"][0]["filecode"]
            embed_url = f"https://vidaraa.cc/e/{filecode}"
            print(f"🎉 Vidara Upload Success! Embed URL: {embed_url}")
            return embed_url
    except Exception as e:
        print(f"Vidara upload execution failed: {e}")
    finally:
        mp.close()
    return None

# Function to upload to GoodStream
def upload_to_goodstream():
    print("\n--- [GoodStream Upload] ---")
    domains = ["https://goodstream.one", "https://goodstream.uno"]
    
    upload_server = None
    active_domain = None
    
    for domain in domains:
        server_url = f"{domain}/api/upload/server?key={GOODSTREAM_KEY}"
        for attempt in range(1, 4):
            try:
                print(f"Getting GoodStream upload server from {domain} (attempt {attempt})...")
                r = requests.get(server_url, impersonate="chrome", timeout=15)
                if r.status_code == 200:
                    data = r.json()
                    if data.get("status") == 200 and data.get("result"):
                        upload_server = data["result"]
                        active_domain = domain
                        break
                print(f"Server response: {r.status_code} - {r.text}")
            except Exception as e:
                print(f"Error on attempt {attempt}: {e}")
            time.sleep(2)
        if upload_server:
            break
            
    if not upload_server:
        print("Failed to get GoodStream upload server from all domains.")
        return None
        
    print(f"GoodStream Upload Server: {upload_server} (using domain {active_domain})")
    
    # Upload file using CurlMime
    print("Uploading file to GoodStream...")
    mp = CurlMime()
    try:
        mp.addpart(
            name="file",
            content_type="video/x-matroska",
            filename="720p.realcugan.mkv",
            local_path=TEST_VIDEO
        )
        upload_url = f"{upload_server}?key={GOODSTREAM_KEY}"
        
        # 5-minute timeout for upload
        r_upload = requests.post(upload_url, multipart=mp, impersonate="chrome", timeout=300)
        print(f"Upload Status Code: {r_upload.status_code}")
        print(f"Upload Response: {r_upload.text}")
        
        res_data = r_upload.json()
        if res_data.get("status") == 200 and res_data.get("result"):
            filecode = res_data["result"][0]["filecode"]
            embed_url = f"{active_domain}/e/{filecode}"
            print(f"🎉 GoodStream Upload Success! Embed URL: {embed_url}")
            return embed_url
    except Exception as e:
        print(f"GoodStream upload execution failed: {e}")
    finally:
        mp.close()
    return None

if __name__ == "__main__":
    vidara_url = upload_to_vidara()
    goodstream_url = upload_to_goodstream()
    print("\n=== Upload Results ===")
    print(f"Vidara Playback Link: {vidara_url}")
    print(f"GoodStream Playback Link: {goodstream_url}")
