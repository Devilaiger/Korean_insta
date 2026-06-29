import os
import shutil
import subprocess

def main():
    base_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    server_dir = os.path.join(base_dir, "Server_for_Korean_insta")
    assets_dir = os.path.join(base_dir, r"app\src\main\assets\plugins")

    gradlew_path = os.path.join(server_dir, "gradlew.bat")
    env = os.environ.copy()
    env["JAVA_HOME"] = r"C:\Program Files\Android\openjdk\jdk-21.0.8"
    
    plugins = ["MovieBoxProvider", "MovieBoxProviderIN", "MovieLinkBDProvider"]
    
    print("Building target plugins...")
    cmd = [gradlew_path] + [f":{p}:make" for p in plugins] + ["--parallel"]
    
    try:
        subprocess.run(
            cmd,
            cwd=server_dir,
            env=env,
            shell=True,
            check=True
        )
        print("Gradle build finished successfully.")
    except subprocess.CalledProcessError as e:
        print(f"Error during Gradle build: {e}")
        return

    # Ensure assets/plugins directory exists
    if not os.path.exists(assets_dir):
        os.makedirs(assets_dir)

    # Copy files
    for p in plugins:
        src = os.path.join(server_dir, p, "build", f"{p}.cs3")
        dest = os.path.join(assets_dir, f"{p}.cs3")
        if os.path.exists(src):
            try:
                shutil.copy2(src, dest)
                print(f"Successfully copied {p}.cs3 to assets (size: {os.path.getsize(dest)} bytes).")
            except Exception as e:
                print(f"Error copying {p}.cs3: {e}")
        else:
            print(f"Warning: Compiled plugin file not found at {src}")

if __name__ == "__main__":
    main()
