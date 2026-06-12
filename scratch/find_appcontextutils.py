import os

def main():
    root_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta"
    for root, dirs, files in os.walk(root_dir):
        for file in files:
            if "AppContextUtils" in file:
                print(f"Found: {os.path.join(root, file)}")

if __name__ == "__main__":
    main()
