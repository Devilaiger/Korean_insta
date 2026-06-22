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

    # Step 1: Build DramaFilesProvider
    print("Building DramaFilesProvider...")
    cmd = ["cmd", "/c", ".\\gradlew :DramaFilesProvider:make --continue"]
    result = subprocess.run(cmd, cwd=server_dir, shell=True)
    print(f"Gradle build finished with return code {result.returncode}")

    # Step 2: Copy plugin if successful
    build_dir = os.path.join(server_dir, "DramaFilesProvider", "build")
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

    if copied:
        print("Build and copy succeeded!")
    else:
        print("Failed to find or copy built plugin!")

if __name__ == "__main__":
    main()
