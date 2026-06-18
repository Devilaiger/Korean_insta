import sys

def main():
    try:
        with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt", "r", encoding="utf-16", errors="ignore") as f:
            content = f.read()
    except Exception as e:
        print(f"Error: {e}")
        return

    lines = content.splitlines()
    print(f"Total lines: {len(lines)}")
    
    app_matches = []
    
    for i, line in enumerate(lines):
        if "19559" in line or "seoulentertainment" in line.lower() or "cloudstream" in line.lower():
            app_matches.append((i+1, line))
            
    print(f"App matches: {len(app_matches)}")
    for idx, line in app_matches[:200]:
        print(f"{idx}: {line}")

if __name__ == "__main__":
    main()
