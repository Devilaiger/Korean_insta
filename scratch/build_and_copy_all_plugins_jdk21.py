import os
import shutil
import subprocess

def main():
    base_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    server_dir = os.path.join(base_dir, "Server_for_Korean_insta")
    assets_dir = os.path.join(base_dir, r"app\src\main\assets\plugins")

    # Step 1: Run gradlew make to compile all plugins
    print("Running Gradle build for all plugins using JDK 21...")
    gradlew_path = os.path.join(server_dir, "gradlew.bat")
    env = os.environ.copy()
    env["JAVA_HOME"] = r"C:\Program Files\Android\openjdk\jdk-21.0.8"
    
    try:
        subprocess.run(
            [gradlew_path, "make", "--parallel"],
            cwd=server_dir,
            env=env,
            shell=True,
            check=True
        )
        print("Gradle build finished successfully.")
    except subprocess.CalledProcessError as e:
        print(f"Error during parallel Gradle build: {e}")
        # Let's try individual makes
        for p in ["MovieBoxProvider", "MovieBoxProviderIN", "MovieLinkBDProvider"]:
            try:
                print(f"Retrying single build for {p}...")
                subprocess.run(
                    [gradlew_path, f":{p}:make"],
                    cwd=server_dir,
                    env=env,
                    shell=True,
                    check=True
                )
            except Exception as ex:
                print(f"Single build failed for {p}: {ex}")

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
                            try:
                                print(f"  Copied {f} to assets/plugins/")
                            except Exception:
                                print(f"  Copied a plugin to assets/plugins/")
                            copied_count += 1
                        except Exception as e:
                            try:
                                print(f"  Failed to copy {f}: {e}")
                            except Exception:
                                print(f"  Failed to copy a plugin")

    try:
        print(f"\nCompleted! Total plugins copied/updated: {copied_count}")
    except Exception:
        print(f"\nCompleted! Total plugins copied/updated.")

if __name__ == "__main__":
    main()
