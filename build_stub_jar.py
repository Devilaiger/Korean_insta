import zipfile
import os
import shutil

base_jar = r"C:\Users\Anurag\.gradle\caches\8.12\transforms\27c988b49ce081ecb66a0cee388f403c\transformed\jetified-cloudstream.jar"
target_jar = r"C:\Users\Anurag\.gradle\caches\cloudstream\cloudstream\cloudstream.jar"

# Paths to our compiled classes
class_dirs = [
    ("library/build/classes/kotlin/jvm/main", ""),
    ("app/build/intermediates/built_in_kotlinc/prereleaseDebug/compilePrereleaseDebugKotlin/classes", ""),
    ("app/build/intermediates/javac/prereleaseDebug/compilePrereleaseDebugJavaWithJavac/classes", "")
]

print("Backing up target jar if exists...")
if os.path.exists(target_jar):
    try:
        os.remove(target_jar)
    except Exception as e:
        print(f"Could not remove target jar: {e}")

print("Scanning compiled classes to overwrite...")
override_paths = set()
for class_dir, prefix in class_dirs:
    if os.path.exists(class_dir):
        for root, dirs, files in os.walk(class_dir):
            for file in files:
                if file.endswith(".class") or file.endswith(".kotlin_module"):
                    full_path = os.path.join(root, file)
                    rel_path = os.path.relpath(full_path, class_dir)
                    zip_path = os.path.join(prefix, rel_path).replace(os.path.sep, "/")
                    if zip_path.startswith("com/lagradost/cloudstream3/"):
                        continue
                    override_paths.add(zip_path)

print(f"Found {len(override_paths)} classes to overwrite.")

print("Creating merged stub jar...")
with zipfile.ZipFile(target_jar, "w", zipfile.ZIP_DEFLATED) as out_zip:
    # 1. Copy everything from original base jar except overridden ones
    print(f"Copying base classes from: {base_jar}")
    skipped_count = 0
    with zipfile.ZipFile(base_jar, "r") as in_zip:
        for info in in_zip.infolist():
            if info.filename in override_paths:
                skipped_count += 1
                continue
            out_zip.writestr(info, in_zip.read(info.filename))
    print(f"Skipped {skipped_count} overridden base classes.")
            
    # 2. Walk through our compiled class directories and insert them
    for class_dir, prefix in class_dirs:
        if not os.path.exists(class_dir):
            print(f"Warning: Directory does not exist: {class_dir}")
            continue
        print(f"Adding compiled classes from: {class_dir}")
        for root, dirs, files in os.walk(class_dir):
            for file in files:
                if file.endswith(".class") or file.endswith(".kotlin_module"):
                    full_path = os.path.join(root, file)
                    rel_path = os.path.relpath(full_path, class_dir)
                    zip_path = os.path.join(prefix, rel_path).replace(os.path.sep, "/")
                    if zip_path.startswith("com/lagradost/cloudstream3/"):
                        continue
                    with open(full_path, "rb") as f:
                        out_zip.writestr(zip_path, f.read())

print("Successfully built merged stub jar without duplicates!")
