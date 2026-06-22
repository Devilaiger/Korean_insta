import subprocess
import os

def run_cmd(cmd):
    print(f"Running: {' '.join(cmd)}")
    res = subprocess.run(cmd, capture_output=True, text=True)
    if res.returncode != 0:
        print(f"Error: {res.stderr}")
    else:
        print(f"Output: {res.stdout.strip()}")
    return res

def main():
    root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    plugin_path = os.path.join(root, r"app\src\main\assets\plugins\DramaFilesProvider.cs3")
    
    if not os.path.exists(plugin_path):
        print(f"Error: Plugin file does not exist at {plugin_path}")
        return

    # 1. Push to /data/local/tmp
    run_cmd(["adb", "push", plugin_path, "/data/local/tmp/DramaFilesProvider.cs3"])

    packages = ["com.seoulentertainment.app.prerelease.debug", "com.seoulentertainment.app.debug"]
    for pkg in packages:
        print(f"\n--- Installing to package {pkg} ---")
        
        # Verify app is installed
        check = subprocess.run(["adb", "shell", f"pm path {pkg}"], capture_output=True, text=True)
        if pkg not in check.stdout:
            print(f"Package {pkg} is not installed on device. Skipping.")
            continue
            
        # Create directory
        run_cmd(["adb", "shell", "run-as", pkg, "mkdir", "-p", "files/Extensions/Prebuilt"])
        
        # Delete existing file first to avoid "Permission denied" on read-only files
        run_cmd(["adb", "shell", "run-as", pkg, "rm", "-f", "files/Extensions/Prebuilt/DramaFilesProvider.cs3"])
        
        # Copy file
        run_cmd(["adb", "shell", "run-as", pkg, "cp", "/data/local/tmp/DramaFilesProvider.cs3", "files/Extensions/Prebuilt/DramaFilesProvider.cs3"])
        
        # Set permissions to read-only/read-write
        run_cmd(["adb", "shell", "run-as", pkg, "chmod", "666", "files/Extensions/Prebuilt/DramaFilesProvider.cs3"])
        
        # Clear plugin preference cache to force copy/reload
        run_cmd(["adb", "shell", "run-as", pkg, "rm", "-f", "shared_prefs/prebuilt_plugins_pref.xml"])
        
        # Restart app
        print(f"Restarting {pkg}...")
        run_cmd(["adb", "shell", "am", "force-stop", pkg])
        
        # Start main activity
        run_cmd(["adb", "shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"])

if __name__ == "__main__":
    main()
