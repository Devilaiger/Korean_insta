import subprocess

def main():
    try:
        res = subprocess.run(["adb", "logcat", "-d"], capture_output=True, text=True, encoding="utf-8", errors="ignore")
        lines = res.stdout.splitlines()
        
        # Filter lines matching MovieBox, cncverse, or errors/exceptions
        moviebox_lines = []
        for l in lines:
            ll = l.lower()
            if "moviebox" in ll or "cncverse" in ll or ("com.seoulentertainment.app" in l and ("exception" in ll or "error" in ll or "failed" in ll)):
                moviebox_lines.append(l)
                
        print(f"Total matching lines found: {len(moviebox_lines)}")
        for l in moviebox_lines[-150:]:
            print(l)
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
