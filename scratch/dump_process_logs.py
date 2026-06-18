import sys

def main():
    try:
        with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt", "r", encoding="utf-16", errors="ignore") as f:
            content = f.read()
    except Exception as e:
        print(f"Error: {e}")
        return

    lines = content.splitlines()
    app_lines = []
    for line in lines:
        if "19559" in line:
            app_lines.append(line)
            
    outpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\pid_19559_logs.txt"
    with open(outpath, "w", encoding="utf-8") as out:
        for line in app_lines:
            out.write(line + "\n")
            
    print(f"Successfully wrote {len(app_lines)} lines to {outpath}")

if __name__ == "__main__":
    main()
