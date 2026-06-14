import os
import zipfile

def main():
    build_dir = r".\app\build"
    print(f"Searching for MovieSearchResponse in {build_dir}...")
    for root, dirs, files in os.walk(build_dir):
        for file in files:
            filepath = os.path.join(root, file)
            # Skip the known app compilation JARs
            if "compile_app_classes_jar" in filepath or "runtime_app_classes_jar" in filepath:
                continue
            if file == "MovieSearchResponse.class":
                print(f"Found class file: {filepath}")
            elif file.endswith(".jar"):
                try:
                    with zipfile.ZipFile(filepath, 'r') as z:
                        names = z.namelist()
                        if 'com/lagradost/cloudstream3/MovieSearchResponse.class' in names:
                            data = z.read('com/lagradost/cloudstream3/MovieSearchResponse.class')
                            has_set_year = b'setYear' in data
                            print(f"Found in JAR: {filepath} (has setYear: {has_set_year})")
                except Exception:
                    pass

if __name__ == "__main__":
    main()
