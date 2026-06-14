import os
import zipfile

def search_jar_files():
    build_dir = r".\app\build\intermediates"
    if not os.path.exists(build_dir):
        print("Build intermediates directory not found")
        return
        
    print(f"Scanning for JAR/AAR files in {build_dir}...")
    for root, dirs, files in os.walk(build_dir):
        for file in files:
            if file.endswith(".jar") or file.endswith(".aar"):
                filepath = os.path.join(root, file)
                try:
                    if file.endswith(".aar"):
                        # For AARs, we might need to extract classes.jar inside it
                        with zipfile.ZipFile(filepath, 'r') as aar_zip:
                            if 'classes.jar' in aar_zip.namelist():
                                with zipfile.ZipFile(aar_zip.open('classes.jar'), 'r') as classes_zip:
                                    check_zip(filepath + "::classes.jar", classes_zip)
                    else:
                        with zipfile.ZipFile(filepath, 'r') as z:
                            check_zip(filepath, z)
                except Exception as e:
                    pass

def check_zip(path, z):
    names = z.namelist()
    if 'com/lagradost/cloudstream3/MovieSearchResponse.class' in names:
        data = z.read('com/lagradost/cloudstream3/MovieSearchResponse.class')
        has_set_year = b'setYear' in data
        print(f"Found in: {path} (has setYear: {has_set_year})")

if __name__ == "__main__":
    search_jar_files()
