import os
import re

def main():
    root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
    # Matches patterns like BuildConfig.FIELD_NAME or com.package.BuildConfig.FIELD_NAME
    # We want to catch the field name. Let's use a regex.
    pattern = re.compile(r'\bBuildConfig\.([A-Za-z0-9_]+)')
    
    fields = set()
    
    for dirpath, dirnames, filenames in os.walk(root):
        for filename in filenames:
            if filename.endswith('.kt') or filename.endswith('.java'):
                filepath = os.path.join(dirpath, filename)
                try:
                    with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                        content = f.read()
                        matches = pattern.findall(content)
                        for m in matches:
                            # Skip standard library/build fields if any
                            if m not in ('LIBRARY_PACKAGE_NAME', 'BUILD_TYPE', 'DEBUG', 'VERSION_NAME', 'VERSION_CODE'):
                                fields.add(m)
                except Exception as e:
                    pass
                    
    print("Found BuildConfig fields used in source code:")
    for f in sorted(fields):
        print(f"  - {f}")

if __name__ == "__main__":
    main()
