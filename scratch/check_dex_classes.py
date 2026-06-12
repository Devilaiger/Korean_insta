import zipfile
import re
import os
import io

apk_path = r"app/build/outputs/apk/prerelease/debug/app-prerelease-debug.apk"
if not os.path.exists(apk_path):
    print("APK does not exist!")
    exit(1)

apk = zipfile.ZipFile(apk_path)
tb_path = "assets/plugins/Tamilblasters.cs3"
if tb_path not in apk.namelist():
    print("Tamilblasters.cs3 not in APK assets!")
    exit(1)

tb_data = apk.read(tb_path)
tb_zip = zipfile.ZipFile(io.BytesIO(tb_data))
dex_data = tb_zip.read("classes.dex")

classes = set(re.findall(b'L[a-zA-Z0-9_/\\$]+;', dex_data))
decoded = sorted(list(set([c.decode('utf-8', errors='ignore') for c in classes])))
print("Classes in packaged Tamilblasters.cs3:")
for d in decoded:
    if "tamilblasters" in d or "example" in d:
        print("  ", d)

