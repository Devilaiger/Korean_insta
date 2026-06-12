import os
import shutil

def copy_file(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copy2(src, dst)
    print(f"Copied: {src} -> {dst}")

def main():
    gradle_cache_dir = r"C:\Users\Anurag\.gradle\caches\modules-2\files-2.1"
    local_repo_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\local-repo"
    
    # Files mapping: (source subpath under gradle_cache_dir, destination subpath under local_repo_dir)
    mappings = [
        # Redirect marker dependency
        (
            r"com.github.recloudstream\gradle\master-SNAPSHOT\65f7c06cdc7186b0f34d2c31dbc1eb13c039b149\gradle-master-SNAPSHOT.pom",
            r"com\github\recloudstream\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.pom"
        ),
        (
            r"com.github.recloudstream\gradle\master-SNAPSHOT\664984c8b79088a5066222818cfebebc80601303\gradle-master-SNAPSHOT.jar",
            r"com\github\recloudstream\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.jar"
        ),
        # Plugin implementation
        (
            r"com.github.recloudstream.gradle\gradle\master-SNAPSHOT\7416445a0b6364dc436c423c24d70ad6ff46c8cb\gradle-master-SNAPSHOT.pom",
            r"com\github\recloudstream\gradle\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.pom"
        ),
        (
            r"com.github.recloudstream.gradle\gradle\master-SNAPSHOT\77cd96895dce073e2c6ba08a1c7c86557b3fbb46\gradle-master-SNAPSHOT.module",
            r"com\github\recloudstream\gradle\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.module"
        ),
        (
            r"com.github.recloudstream.gradle\gradle\master-SNAPSHOT\b634d04802a76e6564d66b76472f4062d669460c\gradle-master-SNAPSHOT.jar",
            r"com\github\recloudstream\gradle\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.jar"
        )
    ]
    
    for src_rel, dst_rel in mappings:
        src_path = os.path.join(gradle_cache_dir, src_rel)
        dst_path = os.path.join(local_repo_dir, dst_rel)
        if os.path.exists(src_path):
            copy_file(src_path, dst_path)
        else:
            print(f"Warning: Source path does not exist: {src_path}")

if __name__ == "__main__":
    main()
