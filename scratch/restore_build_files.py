import os
import shutil

def main():
    src_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Seoul_Entertainments_repo"
    dst_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
    
    files_to_copy = [
        "build.gradle.kts",
        "gradle.properties",
        "gradlew",
        "gradlew.bat",
        "settings.gradle.kts",
    ]
    
    for filename in files_to_copy:
        src = os.path.join(src_dir, filename)
        dst = os.path.join(dst_dir, filename)
        if os.path.exists(src):
            shutil.copy2(src, dst)
            print(f"[COPIED] {filename}")
        else:
            print(f"[MISSING IN BACKUP] {filename}")
            
    # Also copy the gradle wrapper directory
    src_wrapper = os.path.join(src_dir, "gradle", "wrapper")
    dst_wrapper = os.path.join(dst_dir, "gradle", "wrapper")
    if os.path.exists(src_wrapper):
        os.makedirs(dst_wrapper, exist_ok=True)
        for item in os.listdir(src_wrapper):
            shutil.copy2(os.path.join(src_wrapper, item), os.path.join(dst_wrapper, item))
        print("[COPIED] gradle/wrapper contents")

if __name__ == "__main__":
    main()
