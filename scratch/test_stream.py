import requests

def test_request(url, headers, name):
    print(f"\n--- Testing: {name} ---")
    try:
        resp = requests.get(url, headers=headers, timeout=10)
        print(f"Status: {resp.status_code}")
        print(f"Response headers: {dict(resp.headers)}")
        if resp.status_code == 200:
            print("Success! Body preview:")
            print(resp.text[:200])
        else:
            print("Failed.")
    except Exception as e:
        print(f"Error: {e}")

def main():
    # Fresh URL from browser subagent
    url = "https://enc9.goodstream.one/hls2/04/00090/8lxi680d3r3j_,l,n,h,x,.urlset/master.m3u8?t=yijdg7O6UgX25SRDXvUnzqW3ldqJe_JHaodsQQ3OWv4&s=1780884668&e=43200&v=308332308&srv=s5&i=0.3&sp=0"
    
    # 1. Test with goodstream referer (from webview)
    headers_webview = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36",
        "Referer": "https://goodstream.one/",
        "Origin": "https://goodstream.one"
    }
    test_request(url, headers_webview, "WebView Headers (Goodstream Referer)")
    
    # 3. Test with exact WebView-intercepted headers from logcat (excluding the SomeTV overrides)
    headers_exact_webview = {
        "user-agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36",
        "accept": "*/*",
        "sec-ch-ua": '"Not;A=Brand";v="8", "Chromium";v="150", "Android WebView";v="150"',
        "sec-ch-ua-mobile": "?1",
        "sec-ch-ua-platform": '"Android"',
        "origin": "https://goodstream.one",
        "referer": "https://goodstream.one/"
    }
    test_request(url, headers_exact_webview, "Exact WebView Intercepted Headers")

if __name__ == "__main__":
    main()
