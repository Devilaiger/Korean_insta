def main():
    filepath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\library\src\commonMain\kotlin\com\seoulentertainment\app\MainAPI.kt"
    with open(filepath, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    for idx, line in enumerate(lines):
        if "base64" in line.lower():
            print(f"Line {idx+1}: {line.strip()}")

if __name__ == "__main__":
    main()
