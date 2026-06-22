import sys
import io
import subprocess

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def main():
    print("Dumping logcat for loadLinks / RepoLink / DramaFiles...")
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "4000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    # Print lines that contain interesting keywords
    keywords = ["loadlinks", "repolink", "dramafiles", "exception", "error", "failed", "mainapi"]
    for idx, line in enumerate(lines):
        if any(kw in line.lower() for kw in keywords):
            print(f"{idx}: {line}")

if __name__ == "__main__":
    main()
