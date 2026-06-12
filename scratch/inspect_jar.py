import zipfile

jar_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\local-repo\com\github\recloudstream\gradle\gradle\master-SNAPSHOT\gradle-master-SNAPSHOT.jar"

with zipfile.ZipFile(jar_path, 'r') as jar:
    for name in jar.namelist():
        if name.endswith(".class"):
            data = jar.read(name)
            if b"com/lagradost/cloudstream3/plugins/CloudstreamPlugin" in data:
                print(f"Found internal path in: {name}")
            if b"com.lagradost.cloudstream3.plugins.CloudstreamPlugin" in data:
                print(f"Found dot path in: {name}")
