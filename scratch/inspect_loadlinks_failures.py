import sys
import io
import subprocess

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def main():
    print("Dumping and analyzing logcat...")
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "8000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    # We want to print any line containing DramaFiles, loadLinks, or any exception/error trace near them.
    # Let's find index of lines mentioning loadLinks or DramaFiles
    for idx, line in enumerate(lines):
        if "dramafiles" in line.lower() or "loadlinks" in line.lower() or "mainapi" in line.lower():
            # Print a window around this line to see context
            start = max(0, idx - 3)
            end = min(len(lines), idx + 8)
            print(f"--- Context around line {idx} ---")
            for k in range(start, end):
                print(f"{k}: {lines[k]}")
            print("-" * 40)

if __name__ == "__main__":
    main()
