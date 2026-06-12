import os
import sys
import re
import requests
import concurrent.futures

# Reconfigure stdout/stderr to use UTF-8
sys.stdout.reconfigure(encoding='utf-8')
sys.stderr.reconfigure(encoding='utf-8')

BASE_DIR = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"

# Regex patterns to extract mainUrl
url_pattern = re.compile(r'override\s+(?:var|val)\s+mainUrl\s*(?::\s*String)?\s*=\s*"([^"]+)"')
url_pattern_fallback = re.compile(r'mainUrl\s*=\s*"([^"]+)"')

# User agent to bypass basic blocks
HEADERS = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8"
}

def extract_main_url(project_dir):
    """Walk through src directory to find kotlin files and extract mainUrl."""
    src_dir = os.path.join(project_dir, "src")
    if not os.path.exists(src_dir):
        return None
        
    for root, _, files in os.walk(src_dir):
        for file in files:
            if file.endswith(".kt"):
                filepath = os.path.join(root, file)
                try:
                    with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                        content = f.read()
                        # Try primary pattern
                        match = url_pattern.search(content)
                        if match:
                            return match.group(1)
                        # Try fallback pattern
                        match = url_pattern_fallback.search(content)
                        if match:
                            return match.group(1)
                except Exception as e:
                    # Avoid special chars in logs
                    pass
    return None

def check_url(url):
    """Pings a URL and returns status information."""
    if not url:
        return "N/A", "No URL extracted", 0
    if not (url.startswith("http://") or url.startswith("https://")):
        if "." in url:
            url = "https://" + url
        else:
            return "Invalid", f"Invalid URL: {url}", 0

    try:
        # Try HEAD request first for speed, fallback to GET if HEAD is not allowed
        try:
            resp = requests.head(url, headers=HEADERS, timeout=5, allow_redirects=True)
            status_code = resp.status_code
        except requests.RequestException:
            resp = requests.get(url, headers=HEADERS, timeout=5, allow_redirects=True)
            status_code = resp.status_code
            
        if status_code >= 200 and status_code < 400:
            return "Online", f"HTTP {status_code}", status_code
        elif status_code == 403 or status_code == 401:
            return "Online (CF Protected)", f"HTTP {status_code} (Cloudflare)", status_code
        else:
            return "Offline", f"HTTP {status_code}", status_code
    except requests.exceptions.Timeout:
        return "Offline", "Timeout (5s)", 0
    except requests.exceptions.ConnectionError:
        return "Offline", "Connection Refused", 0
    except Exception as e:
        return "Offline", "Error", 0

def process_project(project_name):
    project_dir = os.path.join(BASE_DIR, project_name)
    if not os.path.isdir(project_dir) or project_name in [".git", ".github", ".gradle", ".kotlin", ".vscode", "build", "gradle"]:
        return None
    if not os.path.exists(os.path.join(project_dir, "build.gradle.kts")):
        return None
        
    main_url = extract_main_url(project_dir)
    status, details, code = check_url(main_url)
    
    return {
        "name": project_name,
        "url": main_url or "N/A",
        "status": status,
        "details": details
    }

def main():
    print("Starting verification of all extensions in Server_for_Korean_insta...")
    projects = sorted(os.listdir(BASE_DIR))
    
    results = []
    # Use ThreadPoolExecutor to verify URLs concurrently
    with concurrent.futures.ThreadPoolExecutor(max_workers=25) as executor:
        futures = {executor.submit(process_project, p): p for p in projects}
        for future in concurrent.futures.as_completed(futures):
            res = future.result()
            if res:
                results.append(res)
                # Clean printing to avoid unicode crashes on print
                try:
                    name_clean = res['name'].encode('ascii', errors='ignore').decode('ascii')
                    status_clean = res['status'].encode('ascii', errors='ignore').decode('ascii')
                    details_clean = res['details'].encode('ascii', errors='ignore').decode('ascii')
                    print(f"Verified {name_clean}: {status_clean} ({details_clean})")
                except:
                    pass
                
    # Sort results by name
    results.sort(key=lambda x: x["name"])
    
    # Save results to a report file
    report_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\verification_report.txt"
    with open(report_path, "w", encoding="utf-8") as f:
        f.write("=== KOREAN INSTA EXTENSION VERIFICATION SWEEP ===\n")
        f.write(f"Total Extensions: {len(results)}\n\n")
        
        # Summary
        online_count = sum(1 for r in results if "Online" in r["status"])
        offline_count = sum(1 for r in results if r["status"] == "Offline")
        no_url_count = sum(1 for r in results if r["status"] == "N/A")
        
        f.write(f"Online/Reachable: {online_count}\n")
        f.write(f"Offline/Timeout: {offline_count}\n")
        f.write(f"No Static URL: {no_url_count}\n\n")
        
        f.write(f"{'Extension Name':<30} | {'Status':<20} | {'URL':<60} | {'Details'}\n")
        f.write("-" * 140 + "\n")
        for r in results:
            f.write(f"{r['name']:<30} | {r['status']:<20} | {r['url']:<60} | {r['details']}\n")
            
    print(f"\nVerification complete. Summary saved to {report_path}")
    print(f"Online: {online_count}, Offline: {offline_count}, No URL: {no_url_count}")

if __name__ == "__main__":
    main()
