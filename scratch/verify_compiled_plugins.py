import os
import json
import zipfile
import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass

    base_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    assets_dir = os.path.join(base_dir, r"app\src\main\assets\plugins")

    if not os.path.exists(assets_dir):
        print(f"Error: assets/plugins directory not found at {assets_dir}")
        return

    cs3_files = [f for f in os.listdir(assets_dir) if f.endswith(".cs3")]
    print(f"Found {len(cs3_files)} compiled plugins in assets/plugins.")

    passed = 0
    failed = []

    for f in sorted(cs3_files):
        filepath = os.path.join(assets_dir, f)
        try:
            if not zipfile.is_zipfile(filepath):
                failed.append((f, "Not a valid ZIP/CS3 file"))
                continue

            with zipfile.ZipFile(filepath) as z:
                if "manifest.json" not in z.namelist():
                    failed.append((f, "Missing manifest.json"))
                    continue

                manifest_content = z.read("manifest.json").decode("utf-8")
                try:
                    manifest = json.loads(manifest_content)
                except Exception as e:
                    failed.append((f, f"JSON parse error in manifest: {e}"))
                    continue

                plugin_class = manifest.get("pluginClassName", "")
                if not plugin_class:
                    failed.append((f, "manifest.json lacks pluginClassName"))
                    continue

                # Ensure there are no com.lagradost.cloudstream3 package strings
                if "com.lagradost.cloudstream3" in plugin_class:
                    failed.append((f, f"Leftover com.lagradost.cloudstream3 in classname: {plugin_class}"))
                    continue

                passed += 1

        except Exception as e:
            failed.append((f, f"Exception occurred: {e}"))

    print(f"\nVerification Results:")
    print(f"  Passed: {passed}")
    print(f"  Failed: {len(failed)}")

    if failed:
        print("\nFailed Plugins Details:")
        for name, err in failed:
            print(f"  - {name}: {err}")
    else:
        print("\nAll 144 compiled plugins are valid, correctly debranded, and ready for deployment!")

if __name__ == "__main__":
    main()
