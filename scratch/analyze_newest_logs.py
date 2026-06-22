import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        import io
        sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

    pid = "10437"
    keywords = ["dramafiles", "loadlinks", "exoplayer", "exception", "error", "fail", "seoulentertainment", "repolink", "nicehttp"]
    
    with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\captured_live_logs.txt", "r", encoding="utf-8", errors="ignore") as f:
        lines = f.readlines()
        
    print(f"Analyzing {len(lines)} lines for PID {pid}...")
    for idx, line in enumerate(lines):
        if pid in line:
            if any(kw in line.lower() for kw in keywords):
                print(f"{idx}: {line.strip()}")

if __name__ == "__main__":
    main()
