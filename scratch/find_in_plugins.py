import os
import zipfile

def search_plugins():
    plugins_dir = r"app/src/main/assets/plugins"
    if not os.path.exists(plugins_dir):
        print("Plugins directory not found")
        return
        
    print(f"Scanning plugins in {plugins_dir}...")
    for file in os.listdir(plugins_dir):
        if file.endswith(".cs3"):
            filepath = os.path.join(plugins_dir, file)
            try:
                with zipfile.ZipFile(filepath, 'r') as z:
                    if 'classes.dex' in z.namelist():
                        data = z.read('classes.dex')
                        if b'Lcom/lagradost/cloudstream3/MovieSearchResponse;' in data:
                            print(f"Found MovieSearchResponse in plugin: {file}")
            except Exception as e:
                print(f"Error reading {file}: {e}")

if __name__ == "__main__":
    search_plugins()
