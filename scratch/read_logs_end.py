def main():
    path = "scratch/app_logcat.txt"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        lines = f.readlines()
    print(f"Total lines: {len(lines)}")
    for idx, line in enumerate(lines[-150:]):
        try:
            print(f"Line {len(lines) - 150 + idx + 1}: {line.strip()}")
        except UnicodeEncodeError:
            print(f"Line {len(lines) - 150 + idx + 1} [Enc Error]: {line.strip().encode('ascii', errors='replace').decode('ascii')}")

if __name__ == "__main__":
    main()
