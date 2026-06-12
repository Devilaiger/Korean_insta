def main():
    lines_to_print = []
    start_found = False
    
    with open("scratch/app_logcat.txt", "r", encoding="utf-8", errors="replace") as f:
        for i, line in enumerate(f):
            if i + 1 >= 12770:
                if "15100" in line:
                    try:
                        print(f"Line {i+1}: {line.strip()}")
                    except UnicodeEncodeError:
                        print(f"Line {i+1} [Enc Error]: {line.strip().encode('ascii', errors='replace').decode('ascii')}")

if __name__ == "__main__":
    main()
