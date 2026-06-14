import subprocess

def check():
    try:
        proc = subprocess.run(["adb", "logcat", "-d"], capture_output=True)
        lines = proc.stdout.decode("utf-8", errors="replace").splitlines()
        
        matched = []
        for line in lines:
            if " 11853 " in line:
                matched.append(line)
        
        # Write to utf-8 file
        with open(r"C:\Users\Anurag\.gemini\antigravity-ide\brain\53d02d80-a923-402a-8688-0058f636288d\temp_pid_logs_utf8.txt", "w", encoding="utf-8") as f:
            f.write(f"Total matched lines for PID 11853: {len(matched)}\n")
            for m in matched:
                f.write(m + "\n")
        print("Success")
    except Exception as e:
        print("Error:", e)

if __name__ == "__main__":
    check()
