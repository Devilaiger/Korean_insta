import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\captured_live_logs.txt"
    try:
        with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    for i, line in enumerate(lines):
        if "CastleTvProvider" in line:
            print(f"{i+1}: {line.encode('ascii', errors='replace').decode('ascii')}")

if __name__ == "__main__":
    main()
