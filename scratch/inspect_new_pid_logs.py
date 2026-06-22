import sys
import io
import subprocess

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def main():
    pid = "10403"
    print(f"Dumping logcat for PID {pid}...")
    logcat = subprocess.run(["adb", "logcat", "-d"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    app_lines = [line for line in lines if f" {pid} " in line]
    print(f"Total lines for app {pid}: {len(app_lines)}")
    
    # Print the last 300 lines of the app execution
    for line in app_lines[-300:]:
        print(line)

if __name__ == "__main__":
    main()
