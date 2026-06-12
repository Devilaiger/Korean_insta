import zipfile
import re

jar_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\local-repo\com\github\recloudstream\gradle\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.jar"

try:
    with zipfile.ZipFile(jar_path, 'r') as z:
        for name in z.namelist():
            if name.endswith(".class"):
                data = z.read(name)
                # Search for any references to http, https, or .jar in class files
                content_str = data.decode('utf-8', errors='ignore')
                urls = re.findall(r'https?://[^\s"\'()<>]+', content_str)
                if urls:
                    print(f"Found URLs in {name}: {urls}")
except Exception as e:
    print("Error:", e)
