import subprocess

def main():
    # Fetch last 3000 lines of logcat
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "3000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    # Let's print any log line that belongs to our app com.seoulentertainment.app.prerelease.debug (PID 5997)
    app_lines = [line for line in lines if " 5997 " in line or "com.seoulentertainment" in line]
    print(f"Found {len(app_lines)} lines for the app:")
    for line in app_lines[-100:]: # print last 100 lines
        print(line)

if __name__ == "__main__":
    main()
