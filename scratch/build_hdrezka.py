import os
import subprocess
import shutil
import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass

    root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    server_dir = os.path.join(root, "Server_for_Korean_insta")
    assets_dir = os.path.join(root, r"app\src\main\assets\plugins")

    # Step 1: Patch imports
    print("Patching imports...")
    subprocess.run(["python", "patch_plugin_imports.py"], cwd=root, check=True)

    # Step 2: Build HDrezkaProvider
    print("Building HDrezkaProvider...")
    cmd = ["cmd", "/c", ".\\gradlew :HDrezkaProvider:make --continue --offline"]
    result = subprocess.run(cmd, cwd=server_dir, shell=True)
    print(f"Gradle build finished with return code {result.returncode}")

    # Step 3: Copy plugin if successful
    build_dir = os.path.join(server_dir, "HDrezkaProvider", "build")
    copied = False
    if os.path.exists(build_dir):
        for file in os.listdir(build_dir):
            if file.endswith(".cs3"):
                src = os.path.join(build_dir, file)
                dest = os.path.join(assets_dir, file)
                shutil.copy2(src, dest)
                print(f"Copied built plugin: {file} -> {dest}")
                copied = True
                break

    # Step 4: Unpatch imports
    print("Reverting imports...")
    subprocess.run(["python", "unpatch_plugin_imports.py"], cwd=root, check=True)

    if copied:
        print("Build and copy succeeded!")
    else:
        print("Failed to find or copy built plugin!")

if __name__ == "__main__":
    main()
