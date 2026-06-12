import os
import sys
import re

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass
        
    root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
    subprojects = {}
    
    # regex for package statement
    package_pattern = re.compile(r'^\s*package\s+([a-zA-Z0-9_.]+)', re.MULTILINE)
    
    for item in os.listdir(root):
        item_path = os.path.join(root, item)
        if os.path.isdir(item_path) and os.path.exists(os.path.join(item_path, "build.gradle.kts")):
            found_package = None
            for dirpath, dirnames, filenames in os.walk(item_path):
                # skip build folder
                if 'build' in dirpath.split(os.sep):
                    continue
                for filename in filenames:
                    if filename.endswith('.kt') or filename.endswith('.java'):
                        filepath = os.path.join(dirpath, filename)
                        try:
                            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                                content = f.read()
                                m = package_pattern.search(content)
                                if m:
                                    found_package = m.group(1)
                                    break
                        except Exception:
                            pass
                if found_package:
                    break
            if found_package:
                subprojects[item] = found_package
            else:
                subprojects[item] = "com.seoulentertainment" # default fallback
                
    print("Project package mapping:")
    for proj, pkg in sorted(subprojects.items()):
        print(f'"{proj}" to "{pkg}",')

if __name__ == "__main__":
    main()
