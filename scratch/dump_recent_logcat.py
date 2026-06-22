import sys
import io
import subprocess

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def main():
    print("Dumping logcat since cleared...")
    logcat = subprocess.run(["adb", "logcat", "-d"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    print(f"Total lines captured: {len(lines)}")
    
    # We want to search for DramaFiles, loadLinks, AppError, or RepoLink
    keywords = ["dramafiles", "loadlinks", "apperror", "repolink", "exoplayer", "playback", "exception", "seoulentertainment"]
    
    for idx, line in enumerate(lines):
        if any(kw in line.lower() for kw in keywords):
            print(f"{idx}: {line}")

if __name__ == "__main__":
    main()
