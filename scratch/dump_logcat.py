import subprocess

def main():
    try:
        # Run adb logcat -d
        res = subprocess.run(
            ["adb", "logcat", "-d"],
            capture_output=True,
            text=False
        )
        # Decode using utf-8 with ignore/replace to avoid crashes
        log_content = res.stdout.decode('utf-8', errors='replace')
        with open("scratch/app_logcat.txt", "w", encoding="utf-8") as f:
            f.write(log_content)
        print("Successfully dumped logcat to scratch/app_logcat.txt")
    except Exception as e:
        print(f"Error dumping logcat: {e}")

if __name__ == "__main__":
    main()
