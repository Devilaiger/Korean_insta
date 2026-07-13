import os

desktop_dir = r"C:\Users\Anurag\Desktop"
matches = []
for root, dirs, files in os.walk(desktop_dir):
    for file in files:
        if "animesuge" in file.lower():
            full_path = os.path.join(root, file)
            matches.append(full_path)

print(f"Found {len(matches)} files:")
for m in matches:
    print(m)
