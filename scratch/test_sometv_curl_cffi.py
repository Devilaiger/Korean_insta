import sys
import re
from bs4 import BeautifulSoup
from curl_cffi import requests

# Reconfigure stdout/stderr to use UTF-8
sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

def main():
    print("=== STARTING SOMETV & GOODSTREAM STREAM EXTRACTION ===")
    
    url = "https://sometv129.top/view/690"
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    }
    
    # 1. Fetch SomeTV view page
    print(f"Fetching view page: {url}")
    try:
        r = requests.get(url, headers=headers, impersonate="chrome", timeout=15)
        print(f"SomeTV response status: {r.status_code}")
        if r.status_code != 200:
            print("Failed to load SomeTV page.")
            return
            
        soup = BeautifulSoup(r.text, 'html.parser')
        iframe = soup.select_one("iframe")
        if not iframe:
            print("No iframe found on page!")
            return
            
        iframe_src = iframe.get("src")
        if not iframe_src.startswith("http"):
            iframe_src = "https://sometv129.top" + iframe_src
        print(f"Extracted Iframe Src: {iframe_src}")
        
        # 2. Fetch GoodStream iframe URL using curl_cffi
        print(f"\nFetching GoodStream iframe: {iframe_src}")
        iframe_headers = {
            "Referer": url,
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        }
        r_iframe = requests.get(iframe_src, headers=iframe_headers, impersonate="chrome", timeout=15)
        print(f"GoodStream iframe response status: {r_iframe.status_code}")
        
        iframe_html = r_iframe.text
        
        # 3. Extract M3U8 URL and cookie parameters
        m3u8_match = re.search(r'file\s*:\s*"(.*?)"', iframe_html)
        m3u8_url = m3u8_match.group(1) if m3u8_match else None
        
        file_id = re.search(r"file_id',\s*'(\d+)'", iframe_html)
        aff = re.search(r"aff',\s*'(\d+)'", iframe_html)
        ref_url = re.search(r"ref_url',\s*'([^']+)'", iframe_html)
        
        file_id_val = file_id.group(1) if file_id else ""
        aff_val = aff.group(1) if aff else ""
        ref_url_val = ref_url.group(1) if ref_url else ""
        
        print(f"\nExtracted M3U8 URL: {m3u8_url}")
        print(f"Extracted Cookies: file_id={file_id_val}, aff={aff_val}, ref_url={ref_url_val}")
        
        if not m3u8_url:
            print("Failed to extract M3U8 URL from GoodStream iframe.")
            return
            
        # 4. Fetch the M3U8 stream URL using curl_cffi
        cookie_str = f"file_id={file_id_val}; aff={aff_val}; ref_url={ref_url_val}"
        m3u8_headers = {
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Referer": "https://goodstream.one/",
            "Origin": "https://goodstream.one",
            "Cookie": cookie_str
        }
        
        print(f"\nFetching M3U8 playlist with impersonated TLS...")
        r_m3u8 = requests.get(m3u8_url, headers=m3u8_headers, impersonate="chrome", timeout=15)
        print(f"M3U8 status code: {r_m3u8.status_code}")
        if r_m3u8.status_code == 200:
            print("🎉 SUCCESS! Master M3U8 Content Preview:")
            print("\n".join(r_m3u8.text.splitlines()[:10]))
            print(f"\nPlayback Data URL: {m3u8_url}")
        else:
            print(f"Failed to fetch M3U8: {r_m3u8.text[:200]}")
            
    except Exception as e:
        print(f"Error occurred: {e}")

if __name__ == "__main__":
    main()
