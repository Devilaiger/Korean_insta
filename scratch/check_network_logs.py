def main():
    path = "scratch/app_logcat.txt"
    keywords = ["cronet", "okhttp", "http", "socket", "connect", "dns", "url", "hls", "ts", "m3u8"]
    import re
    patterns = [re.compile(k, re.IGNORECASE) for k in keywords]
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        for i, line in enumerate(f):
            if i + 1 >= 12770:
                if any(p.search(line) for p in patterns):
                    if not any(x in line for x in ["BLAST", "Surface", "Buffer", "Finsky", "PowerManager", "Wifi"]):
                        try:
                            print(f"Line {i+1}: {line.strip()}")
                        except UnicodeEncodeError:
                            print(f"Line {i+1} [Enc Error]: {line.strip().encode('ascii', errors='replace').decode('ascii')}")

if __name__ == "__main__":
    main()
