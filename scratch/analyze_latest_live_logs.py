import os

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\captured_live_logs.txt"
    if not os.path.exists(logpath):
        print("Log file not found.")
        return

    with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
        content = f.read()

    lines = content.splitlines()
    print(f"Total lines in log: {len(lines)}")

    keywords = ["PluginManager", "com.cncverse", "Castle", "search", "getVideo"]
    
    outpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\castle_matches.txt"
    with open(outpath, 'w', encoding='utf-8') as out:
        for idx, line in enumerate(lines):
            matched_kws = [kw for kw in keywords if kw.lower() in line.lower()]
            if matched_kws:
                out.write(f"Line {idx+1} [matched {matched_kws}]: {line}\n")

    print(f"Successfully wrote matching lines to {outpath}")

if __name__ == "__main__":
    main()
