import zipfile
import os
import tempfile
import shutil

def main():
    jar_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\local-repo\com\github\recloudstream\gradle\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.jar"
    
    if not os.path.exists(jar_path):
        print(f"Error: JAR not found at {jar_path}")
        return
        
    temp_dir = tempfile.mkdtemp()
    try:
        # Extract jar
        with zipfile.ZipFile(jar_path, 'r') as jar:
            jar.extractall(temp_dir)
            
        target_class_path = os.path.join(temp_dir, "com", "lagradost", "cloudstream3", "gradle", "tasks", "CompileDexTask.class")
        if os.path.exists(target_class_path):
            with open(target_class_path, 'rb') as f:
                data = f.read()
                
            old_str = b"com/lagradost/cloudstream3/plugins/CloudstreamPlugin"
            new_str = b"com/seoulentertainment/app/plugins/CloudstreamPlugin"
            
            if old_str in data:
                data = data.replace(old_str, new_str)
                with open(target_class_path, 'wb') as f:
                    f.write(data)
                print("Successfully patched CompileDexTask.class!")
            else:
                print("Warning: Annotation path not found in CompileDexTask.class")
        else:
            print(f"Error: CompileDexTask.class not found in JAR at expected path: {target_class_path}")
            
        # Re-pack jar
        new_jar_path = jar_path + ".new"
        with zipfile.ZipFile(new_jar_path, 'w', zipfile.ZIP_DEFLATED) as jar:
            for root, dirs, files in os.walk(temp_dir):
                for file in files:
                    full_path = os.path.join(root, file)
                    rel_path = os.path.relpath(full_path, temp_dir)
                    jar.write(full_path, rel_path)
                    
        # Overwrite original
        shutil.move(new_jar_path, jar_path)
        print("Re-packaged and replaced JAR successfully!")
        
    finally:
        shutil.rmtree(temp_dir)

if __name__ == "__main__":
    main()
