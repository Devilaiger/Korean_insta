import os
import glob

def main():
    transform_dir = r"C:\Users\Anurag\.gradle\caches\8.12\transforms"
    if not os.path.exists(transform_dir):
        print(f"{transform_dir} not found")
        return
        
    print(f"Scanning for cloudstream transforms in {transform_dir}...")
    for root, dirs, files in os.walk(transform_dir):
        for file in files:
            if "cloudstream" in file.lower() or "transformed" in root.lower() and file.endswith(".jar"):
                jar_path = os.path.join(root, file)
                # print parent files or metadata files in the same directory or sibling directories
                parent = os.path.dirname(root)
                print(f"Found JAR: {jar_path}")
                # check for any descriptor files in parent
                for f in os.listdir(parent):
                    if f.endswith(".bin") or f.endswith(".xml") or f.endswith(".txt") or f.endswith(".properties"):
                        print(f"  Metadata file: {f}")
                        try:
                            with open(os.path.join(parent, f), 'rb') as mf:
                                content = mf.read()
                                # print any printable ASCII/utf-8 strings in content
                                print(f"    Content sample: {content[:200]}")
                        except Exception:
                            pass

if __name__ == "__main__":
    main()
