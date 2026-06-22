import sys
import io
import subprocess

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def main():
    # Fetch last 4000 lines of logcat
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "4000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    # We want to print all logcat lines from com.seoulentertainment.app.prerelease.debug (PID 5997)
    app_lines = []
    for line in lines:
        if "5997" in line:
            app_lines.append(line)
            
    print(f"Total app lines: {len(app_lines)}")
    # Print the last 200 lines to see what happened during the play attempt
    for line in app_lines[-200:]:
        print(line)

if __name__ == "__main__":
    main()
