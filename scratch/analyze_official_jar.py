import os
import zipfile

gradle_caches = r"C:\Users\Anurag\.gradle\caches"
output_file = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\official_cloudstream_imports.txt"

# Find the jetified-cloudstream.jar file in Gradle cache
jar_path = None
for root, dirs, files in os.walk(gradle_caches):
    if "jetified-cloudstream.jar" in files:
        jar_path = os.path.join(root, "jetified-cloudstream.jar")
        # Keep searching to get the latest/active one, or break on the first one
        break

if not jar_path:
    print("Could not find jetified-cloudstream.jar in Gradle cache automatically.")
    # Fallback to the known path from our build log
    fallback = r"C:\Users\Anurag\.gradle\caches\8.12\transforms\57d4acc2828580d6e1f218ec970edf7c\transformed\jetified-cloudstream.jar"
    if os.path.exists(fallback):
        jar_path = fallback

if not jar_path:
    print("Error: jar file not found anywhere.")
    exit(1)

print(f"Found jar file at: {jar_path}")

classes = set()
with zipfile.ZipFile(jar_path, "r") as z:
    for name in z.namelist():
        if name.endswith(".class"):
            # Skip internal compiler classes like metadata, synthetic accessors, etc.
            if "$" in name or "META-INF" in name:
                continue
            # Convert com/lagradost/cloudstream3/MainAPI.class to com.lagradost.cloudstream3.MainAPI
            class_path = name[:-6].replace("/", ".")
            classes.add(class_path)

with open(output_file, "w", encoding="utf-8") as out:
    out.write("==================================================\n")
    out.write(f"OFFICIAL CLOUDSTREAM IMPORTS (from {os.path.basename(jar_path)})\n")
    out.write("==================================================\n")
    for cls in sorted(classes):
        out.write(f"{cls}\n")

print(f"Successfully extracted {len(classes)} classes from official Cloudstream jar to {output_file}")
