import difflib

local_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\AllMovieLandProvider\src\main\kotlin\com\phisher98\AllMovieLandProvider.kt"
download_path = r"C:\Users\Anurag\Downloads\Server_for_Korean_insta1-master\Server_for_Korean_insta1-master\AllMovieLandProvider\src\main\kotlin\com\phisher98\AllMovieLandProvider.kt"

with open(local_path, 'r', encoding='utf-8') as f:
    local_lines = f.readlines()

with open(download_path, 'r', encoding='utf-8') as f:
    download_lines = f.readlines()

diff = difflib.unified_diff(download_lines, local_lines, fromfile='downloads', tofile='local', n=3)
print(''.join(diff))
