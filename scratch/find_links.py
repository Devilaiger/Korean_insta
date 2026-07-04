local_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\AllMovieLandProvider\src\main\kotlin\com\phisher98\AllMovieLandProvider.kt"
download_path = r"C:\Users\Anurag\Downloads\Server_for_Korean_insta1-master\Server_for_Korean_insta1-master\AllMovieLandProvider\src\main\kotlin\com\phisher98\AllMovieLandProvider.kt"

def get_urls(filepath):
    urls = []
    with open(filepath, 'r', encoding='utf-8') as f:
        for line_num, line in enumerate(f, 1):
            if 'http' in line:
                urls.append((line_num, line.strip()))
    return urls

print("--- LOCAL HARDCODED URLS ---")
for line_num, val in get_urls(local_path):
    print(f"Line {line_num}: {val}")

print("\n--- DOWNLOADED HARDCODED URLS ---")
for line_num, val in get_urls(download_path):
    print(f"Line {line_num}: {val}")
