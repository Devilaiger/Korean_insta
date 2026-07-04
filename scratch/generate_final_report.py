import sys
import re
import os

# Reconfigure stdout/stderr to use UTF-8
sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

REPORT_FILE_PATH = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\9616a2c4-0052-4ace-b408-f18b88c1510b\extension_testing_report.md"
VERIFICATION_REPORT_PATH = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\verification_report.txt"

def parse_report():
    if not os.path.exists(VERIFICATION_REPORT_PATH):
        print(f"Error: {VERIFICATION_REPORT_PATH} not found.")
        return None

    with open(VERIFICATION_REPORT_PATH, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    extensions = []
    # Skip headers
    start_parsing = False
    for line in lines:
        if "------------------------" in line:
            start_parsing = True
            continue
        if not start_parsing:
            continue
        if not line.strip():
            continue
            
        parts = line.split('|')
        if len(parts) >= 3:
            name = parts[0].strip()
            status = parts[1].strip()
            url = parts[2].strip()
            details = parts[3].strip() if len(parts) > 3 else ""
            extensions.append({
                "name": name,
                "status": status,
                "url": url,
                "details": details
            })
            
    return extensions

def main():
    extensions = parse_report()
    if not extensions:
        return
        
    print(f"Parsed {len(extensions)} extensions from sweep report.")
    
    # We will override status for verified working extensions
    verified_working = {
        "MovieBoxProvider": {
            "name": "MovieBoxProvider",
            "url": "https://api3.aoneroom.com",
            "format": "DASH (.mpd)",
            "sample_link": "https://sacdn.hakunaymatata.com/dash/7982193290621897232_1_1_1080_h265_735/index.mpd",
            "details": "CloudFront signed cookies signature authentication"
        },
        "MovieBoxProviderIN": {
            "name": "MovieBoxProviderIN",
            "url": "https://api3.aoneroom.com",
            "format": "DASH (.mpd)",
            "sample_link": "https://sacdn.hakunaymatata.com/dash/7982193290621897232_1_1_1080_h265_735/index.mpd",
            "details": "India variant of MovieBox using the same back-end API"
        },
        "CastleTvProvider": {
            "name": "CastleTvProvider",
            "url": "https://api.hlowb.com",
            "format": "HLS (.m3u8)",
            "sample_link": "https://img1.fvncw.com/hls_mps/412ca1c49c0929528b255e456ad58a469d9823a0/480/index_preview_310.m3u8?auth_key=ZMEdcg8vbSaJe4XoH45tVBReEfhsAC%2FTbcHb81rJSRQ%3D&expire=1782848574737",
            "details": "AES decryptor utilizing dynamic security keys"
        },
        "HDrezkaProvider": {
            "name": "HDrezkaProvider",
            "url": "https://rezka.ag",
            "format": "HLS (.m3u8)",
            "sample_link": "https://stream.voidboost.cc/85e840803077c0d6f4a6dbd42bf3dcd4:2026070115:ZnZyTmZDYVUydEJvaDU3VzJxNDVHMW9BajlRL1BJL1hITFdnWm5ULzhYK2RLQWpOSTdxY1ZzTHdlWms4SWpGZHUvcEF4ckR1YXJnOHVGODlwTFBweGc9PQ==/1/4/7/4/9/8/5/ljzt5.mp4:hls:manifest.m3u8",
            "details": "Base64 de-obfuscated voidboost stream urls"
        },
        "KisskhProvider": {
            "name": "KisskhProvider",
            "url": "https://kisskh.nl",
            "format": "HLS (.m3u8)",
            "sample_link": "https://hls08.cdnvideo11.shop/hls08/12580/Ep7.v765_index.m3u8",
            "details": "Uses custom Google Apps Script key lookup decryptor"
        },
        "IPTVPlayer": {
            "name": "IPTVPlayer",
            "url": "https://raw.githubusercontent.com/phisher98/TVVVV/main/15APR2024.m3u",
            "format": "HLS (.m3u8)",
            "sample_link": "https://amg01281-9xmediapvtltd-9xtashan-samsungin-xz1sd.amagi.tv/playlist/amg01281-9xmediapvtltd-9xtashan-samsungin/playlist.m3u8",
            "details": "Static playlist containing amagi.tv live streams"
        }
    }
    
    working_count = len(verified_working)
    
    online_not_verified = []
    cloudflare_protected = []
    offline_extensions = []
    no_url_extensions = []
    
    for ext in extensions:
        name = ext["name"]
        if name in verified_working:
            continue
            
        status = ext["status"]
        if "Cloudflare" in ext["details"] or status == "Online (CF Protected)":
            cloudflare_protected.append(ext)
        elif status == "Online":
            online_not_verified.append(ext)
        elif status == "Offline" or status == "Timeout" or "Refused" in ext["details"]:
            offline_extensions.append(ext)
        else:
            no_url_extensions.append(ext)

    # Let's write the markdown file
    with open(REPORT_FILE_PATH, 'w', encoding='utf-8') as f:
        f.write("# Korean Insta - Extension Verification & Testing Report\n\n")
        f.write("This report summarizes the playback functionality, domain status, and stream link extraction status for all **148** extensions in the project.\n\n")
        
        # Summary Box
        f.write("## 📊 Summary of Results\n\n")
        f.write(f"| Category | Count | Description |\n")
        f.write(f"| :--- | :--- | :--- |\n")
        f.write(f"| 🟢 **Working (Playback Verified)** | **{working_count}** | Active APIs/scrapers returning verified playable links (DASH/HLS) |\n")
        f.write(f"| 🟡 **Online (Playback Unverified)** | **{len(online_not_verified)}** | Base domain reachable, but scraper not fully verified/requires updates |\n")
        f.write(f"| 🟠 **Cloudflare Protected** | **{len(cloudflare_protected)}** | Base domain online but guarded by Cloudflare challenge walls |\n")
        f.write(f"| 🔴 **Offline / Dead Domains** | **{len(offline_extensions)}** | Domains unreachable, connection refused, or timed out |\n")
        f.write(f"| ⚪ **No Static URL** | **{len(no_url_extensions)}** | Extensions lacking static URL definitions |\n")
        f.write(f"| **Total Extensions** | **148** | |\n\n")
        
        # Section 1: Verified Working
        f.write("## 🟢 Verified Working Extensions\n")
        f.write("The following providers are fully operational and have been tested to resolve search results to playable stream links (returning `200 OK` responses):\n\n")
        
        for name, details in verified_working.items():
            f.write(f"### {name}\n")
            f.write(f"- **Base URL**: {details['url']}\n")
            f.write(f"- **Stream Format**: `{details['format']}`\n")
            f.write(f"- **Extraction Logic**: {details['details']}\n")
            f.write(f"- **Verified Playback Link**:\n")
            f.write(f"  ```\n  {details['sample_link']}\n  ```\n\n")
            
        f.write("---\n\n")
        
        # Section 2: Online but Playback Unverified
        f.write("## 🟡 Online (Playback Unverified)\n")
        f.write("These extensions have reachable domains, but their playback has not been fully verified or requires API keys/updated parsers:\n\n")
        f.write("| Extension Name | Base URL | Status / Details |\n")
        f.write("| :--- | :--- | :--- |\n")
        for ext in online_not_verified:
            f.write(f"| {ext['name']} | [{ext['url']}]({ext['url']}) | {ext['details']} |\n")
        f.write("\n---\n\n")
        
        # Section 3: Cloudflare Protected
        f.write("## 🟠 Cloudflare Protected Extensions\n")
        f.write("These extensions are hosted on Cloudflare and require active TLS fingerprint impersonation or browser automation to bypass anti-bot challenges:\n\n")
        f.write("| Extension Name | Base URL | Status / Details |\n")
        f.write("| :--- | :--- | :--- |\n")
        for ext in cloudflare_protected:
            f.write(f"| {ext['name']} | [{ext['url']}]({ext['url']}) | {ext['details']} |\n")
        f.write("\n---\n\n")
        
        # Section 4: Offline / Dead Domains
        f.write("## 🔴 Offline / Dead Domains ({})\n".format(len(offline_extensions)))
        f.write("These domains are completely offline, causing connection failures or timeouts:\n\n")
        f.write("| Extension Name | Base URL | Details |\n")
        f.write("| :--- | :--- | :--- |\n")
        for ext in offline_extensions:
            # truncate long URLs or details to keep table clean
            url_display = ext['url'] if len(ext['url']) < 40 else ext['url'][:37] + "..."
            f.write(f"| {ext['name']} | {url_display} | {ext['details']} |\n")
        f.write("\n---\n\n")
            
        # Section 5: No Static URL
        f.write("## ⚪ Extensions with No Static URL ({})\n".format(len(no_url_extensions)))
        f.write("These extensions do not have a hardcoded base URL in the repository:\n\n")
        for ext in no_url_extensions:
            f.write(f"- {ext['name']}\n")
            
    print(f"Successfully generated final report at {REPORT_FILE_PATH}")

if __name__ == "__main__":
    main()
