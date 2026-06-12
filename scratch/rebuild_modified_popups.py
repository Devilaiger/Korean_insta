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
    
    # Identify all projects that had StarPopupHelper.kt modified
    modified_projects = []
    for dirpath, dirnames, filenames in os.walk(server_dir):
        for filename in filenames:
            if filename == "StarPopupHelper.kt":
                # The project name is the directory directly under Server_for_Korean_insta
                rel = os.path.relpath(dirpath, server_dir)
                parts = rel.split(os.sep)
                if parts and parts[0]:
                    modified_projects.append(parts[0])
                    
    modified_projects = sorted(list(set(modified_projects)))
    
    print(f"Found {len(modified_projects)} modified projects to compile:")
    for proj in modified_projects:
        print(f"  - {proj}")
        
    if not modified_projects:
        print("No modified projects found.")
        return

    # Construct task list: e.g., :SKTechProvider:make
    tasks = []
    for p in modified_projects:
        tasks.append(f":{p}:make")
        
    cmd = [r".\gradlew.bat"] + tasks + ["--continue"]
    
    # Clean old built files first to ensure we don't copy stale ones if compile fails
    for proj in modified_projects:
        build_dir = os.path.join(server_dir, proj, "build")
        if os.path.exists(build_dir):
            for file in os.listdir(build_dir):
                if file.endswith(".cs3"):
                    try:
                        os.remove(os.path.join(build_dir, file))
                    except Exception as e:
                        print(f"Error cleaning {file}: {e}")

    print(f"\nRunning Gradle build command in: {server_dir}")
    print(f"Command: {' '.join(cmd)}")
    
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
        
        for line in process.stdout:
            print(line, end='')
            
        process.wait()
        print(f"\nGradle execution finished with return code {process.returncode}")
        
    except Exception as e:
        print(f"\nError running Gradle command: {e}")
        
    success_count = 0
    failed_count = 0
    print("\nCopying built plugins to assets...")
    for proj in modified_projects:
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
            print(f"  [SUCCESS] Copied {proj} -> {os.path.basename(cs3_file)}")
            success_count += 1
        else:
            print(f"  [FAILED] Could not find built .cs3 file for {proj} in {build_dir}")
            failed_count += 1

    print("\nRebuild complete.")
    print(f"Successfully updated {success_count} / {len(modified_projects)} plugins in assets. Failed: {failed_count}")

if __name__ == "__main__":
    main()
