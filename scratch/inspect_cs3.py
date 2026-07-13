import zipfile
import os

plugins_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins"
if os.path.exists(plugins_dir):
    files = [f for f in os.listdir(plugins_dir) if f.endswith(".cs3")]
    print(f"Found {len(files)} plugins:")
    for f in files:
        path = os.path.join(plugins_dir, f)
        size = os.path.getsize(path)
        print(f" - {f} ({size} bytes)")
        try:
            with zipfile.ZipFile(path, 'r') as z:
                print("   Files inside:")
                for info in z.infolist():
                    print(f"     * {info.filename} ({info.file_size} bytes)")
        except Exception as e:
            print(f"   Error reading zip: {e}")
else:
    print(f"Plugins directory not found: {plugins_dir}")
