import os
import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass
        
    root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    server_dir = os.path.join(root, "Server_for_Korean_insta")
    assets_dir = os.path.join(root, r"app\src\main\assets\plugins")
    
    # Get all projects in Server_for_Korean_insta having build.gradle.kts
    server_projects = []
    for item in os.listdir(server_dir):
        item_path = os.path.join(server_dir, item)
        if os.path.isdir(item_path):
            if os.path.exists(os.path.join(item_path, "build.gradle.kts")):
                server_projects.append(item)
                
    # Get all .cs3 plugin filenames in assets/plugins without extension
    integrated_plugins = set()
    if os.path.exists(assets_dir):
        for item in os.listdir(assets_dir):
            if item.endswith(".cs3"):
                name = item[:-4] # strip .cs3
                integrated_plugins.add(name.lower())

    print(f"Total projects in Server_for_Korean_insta: {len(server_projects)}")
    print(f"Total integrated plugins in assets: {len(integrated_plugins)}")
    
    missing = []
    for proj in server_projects:
        proj_normalized = proj.lower()
        matched = False
        for integrated in integrated_plugins:
            if integrated == proj_normalized or integrated + "provider" == proj_normalized or proj_normalized + "provider" == integrated or integrated.replace(" ", "") == proj_normalized.replace(" ", ""):
                matched = True
                break
        if not matched:
            missing.append(proj)
            
    print(f"Missing plugins ({len(missing)}):")
    for proj in sorted(missing):
        print(f"  - {proj}")

if __name__ == "__main__":
    main()
