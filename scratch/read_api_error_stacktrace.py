import subprocess

def main():
    print("Reading logcat...")
    logcat_output = subprocess.check_output(["adb", "logcat", "-d"], text=True, errors="ignore")
    lines = logcat_output.splitlines()
    
    print("Searching for ApiError...")
    for i, line in enumerate(lines):
        if "ApiError" in line and ("exception" in line.lower() or "error" in line.lower() or "no static method" in line.lower() or "cannot be cast" in line.lower() or "failed" in line.lower() or "crash" in line.lower() or "-----------------" in line):
            print(f"\n--- Match at line {i} ---")
            # print surrounding lines
            start = max(0, i - 25)
            end = min(len(lines), i + 5)
            for j in range(start, end):
                print(f"{j}: {lines[j]}")

if __name__ == "__main__":
    main()
