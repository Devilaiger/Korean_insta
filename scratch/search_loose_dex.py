import os

def main():
    build_dir = r".\app\build"
    print(f"Scanning loose .dex files in {build_dir}...")
    for root, dirs, files in os.walk(build_dir):
        for file in files:
            if file.endswith(".dex"):
                filepath = os.path.join(root, file)
                try:
                    with open(filepath, 'rb') as f:
                        data = f.read()
                    if b'Lcom/lagradost/cloudstream3/MovieSearchResponse;' in data:
                        has_set_year = b'setYear' in data
                        print(f"Found loose dex: {filepath} (has setYear: {has_set_year})")
                except Exception as e:
                    print(f"Error reading {filepath}: {e}")

if __name__ == "__main__":
    main()
