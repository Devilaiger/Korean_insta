import os

local_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
download_dir = r"C:\Users\Anurag\Downloads\Server_for_Korean_insta1-master\Server_for_Korean_insta1-master"

local_mods = {d for d in os.listdir(local_dir) if os.path.isdir(os.path.join(local_dir, d))}
download_mods = {d for d in os.listdir(download_dir) if os.path.isdir(os.path.join(download_dir, d))}

print("Local modules count:", len(local_mods))
print("Downloaded modules count:", len(download_mods))

print("\n--- MODULES ONLY IN LOCAL ---")
for m in sorted(local_mods - download_mods):
    print(m.encode('ascii', 'replace').decode('ascii'))

print("\n--- MODULES ONLY IN DOWNLOADS ---")
for m in sorted(download_mods - local_mods):
    print(m.encode('ascii', 'replace').decode('ascii'))
