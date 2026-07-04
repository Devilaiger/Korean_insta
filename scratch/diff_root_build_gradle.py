import difflib

local_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\build.gradle.kts"
download_path = r"C:\Users\Anurag\Downloads\Server_for_Korean_insta1-master\Server_for_Korean_insta1-master\build.gradle.kts"

try:
    with open(local_path, 'r', encoding='utf-8') as f:
        local_lines = f.readlines()
except Exception as e:
    local_lines = []
    print("Local failed:", e)

try:
    with open(download_path, 'r', encoding='utf-8') as f:
        download_lines = f.readlines()
except Exception as e:
    download_lines = []
    print("Download failed:", e)

diff = difflib.unified_diff(download_lines, local_lines, fromfile='downloads', tofile='local', n=3)
print(''.join(diff))
