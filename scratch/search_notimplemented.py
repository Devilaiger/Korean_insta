import subprocess

def main():
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "10000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    found = False
    for idx, line in enumerate(lines):
        if "NotImplemented" in line or "not implemented" in line.lower() or "kotlin.NotImplementedError" in line:
            print(f"{idx}: {line}")
            found = True
            # print surrounding lines
            start = max(0, idx - 5)
            end = min(len(lines), idx + 15)
            for k in range(start, end):
                print(f"  {k}: {lines[k]}")
            print("-" * 50)
            
    if not found:
        print("No NotImplementedError found in logcat.")

if __name__ == "__main__":
    main()
