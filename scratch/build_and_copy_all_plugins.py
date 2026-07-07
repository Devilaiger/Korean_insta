import os
import shutil
import subprocess
import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass

    base_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    server_dir = os.path.join(base_dir, "Server_for_Korean_insta")
    assets_dir = os.path.join(base_dir, r"app\src\main\assets\plugins")

    # Step 1: Run gradlew make to compile all plugins
    print("Running Gradle build for all plugins...")
    try:
        # Using gradlew.bat from Server_for_Korean_insta folder
        gradlew_path = os.path.join(server_dir, "gradlew.bat")
        result = subprocess.run(
            [gradlew_path, "clean", "make", "--no-daemon", "--parallel"],
            cwd=server_dir,
            shell=True,
            check=True
        )
        print("Gradle build finished successfully.")
    except subprocess.CalledProcessError as e:
        print(f"Error during Gradle build: {e}")
        # Continue to copying whatever built successfully
        pass

    # Step 2: Ensure assets/plugins directory exists
    if not os.path.exists(assets_dir):
        os.makedirs(assets_dir)

    # Step 3: Find and copy all compiled .cs3 files
    print("\nCopying compiled plugins to assets...")
    copied_count = 0
    for item in os.listdir(server_dir):
        item_path = os.path.join(server_dir, item)
        if os.path.isdir(item_path):
            build_cs3_dir = os.path.join(item_path, "build")
            if os.path.exists(build_cs3_dir):
                for f in os.listdir(build_cs3_dir):
                    if f.endswith(".cs3"):
                        src_file = os.path.join(build_cs3_dir, f)
                        dst_file = os.path.join(assets_dir, f)
                        try:
                            shutil.copy2(src_file, dst_file)
                            print(f"  Copied {f} to assets/plugins/")
                            copied_count += 1
                        except Exception as e:
                            print(f"  Failed to copy {f}: {e}")

    print(f"\nCompleted! Total plugins copied/updated: {copied_count}")

if __name__ == "__main__":
    main()
