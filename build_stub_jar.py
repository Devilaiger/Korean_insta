import zipfile
import os
import shutil

def find_base_jar():
    caches_dir = r"C:\Users\Anurag\.gradle\caches"
    candidates = []
    for root, dirs, files in os.walk(caches_dir):
        if "jetified-cloudstream.jar" in files:
            full_path = os.path.join(root, "jetified-cloudstream.jar")
            try:
                with zipfile.ZipFile(full_path, "r") as z:
                    if "com/lagradost/cloudstream3/Episode.class" in z.namelist():
                        candidates.append((full_path, os.path.getmtime(full_path)))
            except Exception:
                pass
    if not candidates:
        raise FileNotFoundError("Could not find official jetified-cloudstream.jar containing Episode.class in Gradle caches.")
    candidates.sort(key=lambda x: x[1], reverse=True)
    return candidates[0][0]


base_jar = find_base_jar()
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

# Automated Validation
def verify_stub_jar(jar_path):
    print("Verifying the generated stub jar...")
    required_classes = [
        "com/lagradost/cloudstream3/Episode.class",
        "com/lagradost/cloudstream3/EpisodeResponse.class",
        "com/lagradost/cloudstream3/MovieSearchResponse.class",
        "com/lagradost/cloudstream3/TvSeriesSearchResponse.class",
        "com/lagradost/cloudstream3/TorrentSearchResponse.class",
        "com/lagradost/cloudstream3/SubtitleFile.class",
        "com/lagradost/cloudstream3/utils/ExtractorLink.class",
        "com/lagradost/cloudstream3/TvType.class",
        "com/lagradost/cloudstream3/SearchQuality.class",
        "com/lagradost/cloudstream3/Score.class",
        "com/lagradost/cloudstream3/MainAPI.class",
        "com/lagradost/cloudstream3/MainAPIKt.class",
    ]
    
    with zipfile.ZipFile(jar_path, "r") as z:
        namelist = z.namelist()
        
        # 1. Verify all required compatibility classes exist in the stub jar
        for cls in required_classes:
            if cls not in namelist:
                raise ValueError(f"Validation Failed: Required compatibility class {cls} is missing from the stub jar!")
            print(f"  [PASS] Found {cls}")
            
        # 2. Scan ALL classes in com/lagradost/cloudstream3 to assert zero references to com/seoulentertainment/app/
        unexpected_ref = b"Lcom/seoulentertainment/app/"
        scanned_count = 0
        for name in namelist:
            if name.startswith("com/lagradost/cloudstream3/") and name.endswith(".class"):
                class_bytes = z.read(name)
                scanned_count += 1
                if unexpected_ref in class_bytes:
                    raise ValueError(f"Validation Failed: Compatibility class {name} contains reference to host package Lcom/seoulentertainment/app/ !")
        print(f"  [PASS] Scanned {scanned_count} compatibility classes; zero host package references found.")


try:
    verify_stub_jar(target_jar)
    print("Validation passed successfully! Stub jar is ready for compilation.")
except Exception as e:
    print(f"ERROR: Stub jar validation failed! {e}")
    # Remove the broken stub jar so builds fail fast
    if os.path.exists(target_jar):
        try:
            os.remove(target_jar)
        except Exception:
            pass
    raise e

