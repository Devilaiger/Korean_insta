import os

server_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
target_import_java = "import com.seoulentertainment.app.plugins.CloudstreamPlugin;"
correct_import_java = "import com.lagradost.cloudstream3.plugins.CloudstreamPlugin;"

target_import_kt = "import com.seoulentertainment.app.plugins.CloudstreamPlugin"
correct_import_kt = "import com.lagradost.cloudstream3.plugins.CloudstreamPlugin"

for root, dirs, files in os.walk(server_dir):
    for f in files:
        if f.endswith(".java") or f.endswith(".kt"):
            path = os.path.join(root, f)
            try:
                with open(path, "r", encoding="utf-8") as file:
                    content = file.read()
                
                updated = False
                if target_import_java in content:
                    content = content.replace(target_import_java, correct_import_java)
                    updated = True
                if target_import_kt in content:
                    content = content.replace(target_import_kt, correct_import_kt)
                    updated = True
                    
                if updated:
                    with open(path, "w", encoding="utf-8") as file:
                        file.write(content)
                    print(f"Fixed imports in: {path}")
            except Exception as e:
                print(f"Failed to process {path}: {e}")
