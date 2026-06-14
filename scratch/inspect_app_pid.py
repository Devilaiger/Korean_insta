import subprocess

def main():
    try:
        res = subprocess.run(
            ["adb", "shell", "pidof", "com.seoulentertainment.app.prerelease.debug"],
            capture_output=True,
            text=True
        )
        pid = res.stdout.strip()
        if pid:
            print(f"Current PID of the app is: {pid}")
        else:
            print("App is not currently running.")
    except Exception as e:
        print(f"Error checking PID: {e}")

if __name__ == "__main__":
    main()
