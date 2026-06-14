import os
import zipfile

def search_in_dir(directory):
    print(f"Searching in {directory}...")
    for root, dirs, files in os.walk(directory):
        for file in files:
            if file.endswith(".jar"):
                jar_path = os.path.join(root, file)
                try:
                    with zipfile.ZipFile(jar_path, 'r') as z:
                        names = z.namelist()
                        if 'com/lagradost/cloudstream3/MovieSearchResponse.class' in names:
                            print(f"Found in JAR: {jar_path}")
                            # Let's inspect if it has setYear
                            data = z.read('com/lagradost/cloudstream3/MovieSearchResponse.class')
                            print(f"  has setYear: {b'setYear' in data}")
                except Exception:
                    pass

if __name__ == '__main__':
    # Search local build folder
    search_in_dir('.')
    # Search Gradle caches
    gradle_cache = os.path.expanduser('~/.gradle/caches')
    if os.path.exists(gradle_cache):
        search_in_dir(gradle_cache)
