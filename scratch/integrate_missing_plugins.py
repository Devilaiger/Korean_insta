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
    
    # Ensure assets directory exists
    os.makedirs(assets_dir, exist_ok=True)
    
    # 1. Identify missing projects before build
    server_projects = []
    for item in os.listdir(server_dir):
        item_path = os.path.join(server_dir, item)
        if os.path.isdir(item_path):
            if os.path.exists(os.path.join(item_path, "build.gradle.kts")):
                server_projects.append(item)
                
    integrated_plugins = set()
    if os.path.exists(assets_dir):
        for item in os.listdir(assets_dir):
            if item.endswith(".cs3"):
                name = item[:-4]
                integrated_plugins.add(name.lower())

    missing = []
    for proj in server_projects:
        proj_normalized = proj.lower()
        matched = False
        for integrated in integrated_plugins:
            if integrated == proj_normalized or integrated + "provider" == proj_normalized or proj_normalized + "provider" == integrated or integrated.replace(" ", "") == proj_normalized.replace(" ", ""):
                matched = True
                break
        if not matched:
            missing.append(proj)

    print(f"Found {len(missing)} missing plugins to integrate.")
    if not missing:
        print("No missing plugins to build.")
        return

    # Run root make task with --continue
    cmd = ["cmd", "/c", ".\\gradlew make --continue"]
    
    print("Running root Gradle build for all plugins...")
    try:
        process = subprocess.Popen(
            cmd,
            cwd=server_dir,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            encoding='utf-8',
            errors='ignore'
        )
        
        # Stream the output line by line
        for line in process.stdout:
            print(line, end='')
            
        process.wait()
        print(f"\nGradle execution finished with return code {process.returncode}")
        
    except Exception as e:
        print(f"\nError running Gradle command: {e}")
        
    # Copy successful builds and count them
    success_count = 0
    fail_count = 0
    failed_plugins = []
    
    print("\nCopying built plugins to assets...")
    for proj in missing:
        build_dir = os.path.join(server_dir, proj, "build")
        cs3_file = None
        if os.path.exists(build_dir):
            for file in os.listdir(build_dir):
                if file.endswith(".cs3"):
                    cs3_file = os.path.join(build_dir, file)
                    break
        
        if cs3_file and os.path.exists(cs3_file):
            dest = os.path.join(assets_dir, os.path.basename(cs3_file))
            shutil.copy2(cs3_file, dest)
            print(f"  [SUCCESS] {proj} -> {os.path.basename(cs3_file)}")
            success_count += 1
        else:
            failed_plugins.append(proj)
            fail_count += 1

    print("\n==============================")
    print(f"Integration Summary:")
    print(f"  Succeeded: {success_count}")
    print(f"  Failed: {fail_count}")
    if failed_plugins:
        print("Failed plugins:")
        for proj in failed_plugins:
            print(f"    - {proj}")
    print("==============================")

if __name__ == "__main__":
    main()
