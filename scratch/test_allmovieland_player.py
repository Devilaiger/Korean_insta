from curl_cffi import requests
import re

url = "https://allmovieland.one/player.js?v=60%20128"

try:
    response = requests.get(url, impersonate="chrome")
    content = response.text
    print("SUCCESS! Status:", response.status_code)
    print("Content length:", len(content))
    print("First 200 chars:")
    print(content[:200])
    
    # Check for domainRegex match
    domain_match = re.search(r"const AwsIndStreamDomain.*'(.*)';", content)
    if domain_match:
        print("MATCHED HOST:", domain_match.group(1))
    else:
        print("NO MATCH for AwsIndStreamDomain!")
except Exception as e:
    print("FAILED to fetch player.js:", e)
