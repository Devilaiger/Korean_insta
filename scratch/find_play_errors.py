import re

def main():
    targets = ["goodstream", "http_status", "exoplayer", "m3u8", "2004", "error", "response"]
    patterns = [re.compile(t, re.IGNORECASE) for t in targets]
    
    count = 0
    with open("scratch/app_logcat.txt", "r", encoding="utf-8", errors="replace") as f:
        for i, line in enumerate(f):
            for pattern in patterns:
                if pattern.search(line):
                    print(f"Line {i+1}: {line.strip()}")
                    count += 1
                    if count >= 100:
                        return
                    break

if __name__ == "__main__":
    main()
