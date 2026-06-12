import os

def main():
    root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
    failing = ["StremioAddon", "SuperStream", "TorraStream", "Ultima"]
    
    for f in failing:
        print(f"=== Generated BuildConfig for {f} ===")
        build_dir = os.path.join(root, f, "build")
        if not os.path.exists(build_dir):
            print("  Build folder does not exist.")
            continue
            
        found = False
        for dirpath, dirnames, filenames in os.walk(build_dir):
            for filename in filenames:
                if filename == "BuildConfig.java" or filename == "BuildConfig.kt":
                    filepath = os.path.join(dirpath, filename)
                    rel_path = os.path.relpath(filepath, root)
                    print(f"  Found: {rel_path}")
                    found = True
                    try:
                        with open(filepath, 'r', encoding='utf-8') as file_obj:
                            lines = file_obj.readlines()
                            # Print first 20 lines
                            for line in lines[:20]:
                                print(f"    {line.strip()}")
                    except Exception as e:
                        print(f"    Error reading file: {e}")
        if not found:
            print("  No generated BuildConfig file found.")

if __name__ == "__main__":
    main()
