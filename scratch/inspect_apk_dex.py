import zipfile
import os

apk_path = r'.\app\build\outputs\apk\prerelease\debug\app-prerelease-debug.apk'
if not os.path.exists(apk_path):
    print("APK not found")
else:
    with zipfile.ZipFile(apk_path, 'r') as z:
        # find classes10.dex or other dex files
        for name in z.namelist():
            if name.endswith('.dex'):
                data = z.read(name)
                has_set_year = b'setYear' in data
                has_movie_resp = b'Lcom/lagradost/cloudstream3/MovieSearchResponse;' in data
                print(f"{name}: contains MovieSearchResponse: {has_movie_resp}, contains setYear: {has_set_year}")
