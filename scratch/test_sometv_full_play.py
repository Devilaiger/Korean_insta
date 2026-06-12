import requests
import re
from bs4 import BeautifulSoup

def test_play():
    # Use sometv127.top as defined in SomeTVProvider
    base_domains = ["https://sometv127.top", "https://sometv128.top"]
    session = requests.Session()
    session.headers.update({
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
    })
    
    # 1. Find a working SomeTV domain and get the latest drama card
    working_domain = None
    for domain in base_domains:
        try:
            print(f"Checking domain: {domain}...")
            r = session.get(domain, timeout=10)
            if r.status_code == 200:
                working_domain = domain
                print(f"Domain {domain} is active and working!")
                break
        except Exception as e:
            print(f"Failed to check {domain}: {e}")
            
    if not working_domain:
        print("No working SomeTV domain found.")
        return
        
    # Let's get the main page to find a view link
    r = session.get(working_domain, timeout=10)
    soup = BeautifulSoup(r.text, "html.parser")
    view_links = [a.get("href") for a in soup.select("a[href*='/view/']")]
    print(f"Found view links: {view_links}")
    if not view_links:
        print("No view links found on homepage.")
        return
        
    # We will pick the first link. Make it absolute.
    view_url = view_links[0]
    if not view_url.startswith("http"):
        view_url = working_domain + view_url
    
    # Let's fetch the view page with some query params if needed, or directly
    # Wait, the app uses view_url and gets iframe. Let's fetch view_url
    print(f"\nFetching drama view url: {view_url}")
    r = session.get(view_url, timeout=10)
    soup = BeautifulSoup(r.text, "html.parser")
    
    iframe = soup.select_one("iframe")
    if not iframe:
        print("No iframe found on the view page.")
        return
        
    iframe_src = iframe.get("src")
    if not iframe_src:
        print("Iframe has no src.")
        return
        
    if not iframe_src.startswith("http"):
        iframe_src = working_domain + iframe_src
        
    print(f"Found Iframe Src: {iframe_src}")
    
    # 2. Fetch the iframe URL
    # Referer should be the view_url
    iframe_headers = {
        "Referer": view_url,
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0"
    }
    print(f"\nFetching iframe src: {iframe_src}")
    r_iframe = session.get(iframe_src, headers=iframe_headers, timeout=10)
    print(f"Iframe response code: {r_iframe.status_code}")
    iframe_html = r_iframe.text
    
    # 3. Extract the M3U8 URL and the cookies variables
    # Let's inspect the javascript on goodstream.one
    m3u8_match = re.search(r'file\s*:\s*"(.*?)"', iframe_html)
    m3u8_url = m3u8_match.group(1) if m3u8_match else None
    
    file_id = re.search(r"file_id',\s*'(\d+)'", iframe_html)
    aff = re.search(r"aff',\s*'(\d+)'", iframe_html)
    ref_url = re.search(r"ref_url',\s*'([^']+)'", iframe_html)
    
    file_id_val = file_id.group(1) if file_id else ""
    aff_val = aff.group(1) if aff else ""
    ref_url_val = ref_url.group(1) if ref_url else ""
    
    print(f"Extracted M3U8 URL: {m3u8_url}")
    print(f"Extracted parameters: file_id={file_id_val}, aff={aff_val}, ref_url={ref_url_val}")
    
    if not m3u8_url:
        print("No M3U8 URL found in iframe HTML. Here is a preview of the iframe HTML:")
        print(iframe_html[:1000])
        return
        
    # 4. Fetch the M3U8 URL with headers and cookies
    cookie_str = f"file_id={file_id_val}; aff={aff_val}; ref_url={ref_url_val}"
    m3u8_headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0",
        "Referer": "https://goodstream.one/",
        "Origin": "https://goodstream.one",
        "Cookie": cookie_str
    }
    
    print(f"\nFetching M3U8: {m3u8_url}")
    print(f"Headers: {m3u8_headers}")
    
    r_m3u8 = session.get(m3u8_url, headers=m3u8_headers, timeout=10)
    print(f"M3U8 response code: {r_m3u8.status_code}")
    print(f"M3U8 response headers: {dict(r_m3u8.headers)}")
    if r_m3u8.status_code == 200:
        print("SUCCESS! Master playlist content:")
        print(r_m3u8.text[:500])
    else:
        print(f"FAILED with body: {r_m3u8.text[:500]}")

if __name__ == "__main__":
    test_play()
