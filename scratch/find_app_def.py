import os

def search_dir(dir_path):
    for root, dirs, files in os.walk(dir_path):
        for file in files:
            if file.endswith(".kt") or file.endswith(".java"):
                filepath = os.path.join(root, file)
                try:
                    with open(filepath, 'r', encoding='utf-8') as f:
                        lines = f.readlines()
                    for idx, line in enumerate(lines):
                        if "val app" in line or "var app" in line or "object app" in line:
                            # Print matching line and its context
                            print(f"{filepath}:{idx+1}: {line.strip()}")
                except Exception as e:
                    pass

def main():
    print("Searching library:")
    search_dir(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\library")
    print("\nSearching app:")
    search_dir(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app")

if __name__ == "__main__":
    main()
