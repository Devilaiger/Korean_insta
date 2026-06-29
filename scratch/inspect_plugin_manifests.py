import zipfile
import json

def inspect_manifest(path):
    print(f"\nManifest for: {path}")
    try:
        with zipfile.ZipFile(path, 'r') as zip_ref:
            manifest_data = zip_ref.read("manifest.json")
            manifest = json.loads(manifest_data)
            print(json.dumps(manifest, indent=2))
    except Exception as e:
        print(f"Error: {e}")

inspect_manifest(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins\MovieBoxProvider.cs3")
inspect_manifest(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins\MovieBoxProviderIN.cs3")
inspect_manifest(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins\MovieLinkBDProvider.cs3")
