import os
import zipfile

def main():
    build_dir = r".\app\build"
    print(f"Scanning every file in {build_dir}...")
    for root, dirs, files in os.walk(build_dir):
        for file in files:
            filepath = os.path.join(root, file)
            # check files directly
            if file == "MovieSearchResponse.class":
                try:
                    with open(filepath, 'rb') as f:
                        data = f.read()
                    print(f"File: {filepath} (has setYear: {b'setYear' in data})")
                except Exception as e:
                    print(f"Error reading class file {filepath}: {e}")
            elif file.endswith(".jar") or file.endswith(".aar") or file.endswith(".zip") or file.endswith(".apk"):
                # don't skip the final apk
                try:
                    with zipfile.ZipFile(filepath, 'r') as z:
                        for name in z.namelist():
                            if 'MovieSearchResponse.class' in name:
                                data = z.read(name)
                                print(f"Inside archive: {filepath} -> {name} (has setYear: {b'setYear' in data})")
                            elif name.endswith('.dex'):
                                # if it's a dex file, check if it contains it
                                data = z.read(name)
                                if b'Lcom/lagradost/cloudstream3/MovieSearchResponse;' in data:
                                    print(f"Inside dex: {filepath} -> {name} (contains MovieSearchResponse: True, setYear: {b'setYear' in data})")
                except Exception as e:
                    pass

if __name__ == "__main__":
    main()
