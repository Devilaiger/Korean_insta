import zipfile
import os

def main():
    apk_path = r'.\app\build\outputs\apk\prerelease\debug\app-prerelease-debug.apk'
    if not os.path.exists(apk_path):
        print("APK not found")
        return
        
    print(f"Inspecting APK structure: {apk_path}")
    with zipfile.ZipFile(apk_path, 'r') as z:
        dex_files = []
        asset_plugins = []
        for name in z.namelist():
            if name.endswith('.dex'):
                dex_files.append((name, len(z.read(name))))
            elif 'assets/plugins' in name:
                asset_plugins.append((name, len(z.read(name))))
                
        print("\nDEX files in APK root:")
        for name, size in sorted(dex_files):
            print(f"  {name}: {size} bytes")
            
        print("\nPlugins in assets:")
        for name, size in sorted(asset_plugins):
            print(f"  {name}: {size} bytes")

if __name__ == "__main__":
    main()
