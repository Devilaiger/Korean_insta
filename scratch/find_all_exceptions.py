import subprocess
import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass
        
    print("Fetching logcat...")
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "8000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    pid = "4316"
    print(f"Filtering logs for PID {pid} since 12:35:00 containing Exception, Error, Fail, or crash traces...")
    
    keywords = ["exception", "error", "failed", "crash", "nosuchmethod", "nullpointer"]
    
    start_filtering = False
    for idx, line in enumerate(lines):
        # We start checking from the time our loadLinks was called (12:35:00 onwards)
        if "12:35:" in line:
            start_filtering = True
            
        if start_filtering and pid in line:
            if any(kw in line.lower() for kw in keywords):
                print(f"--- Line {idx} ---")
                start = max(0, idx - 2)
                end = min(len(lines), idx + 8)
                for k in range(start, end):
                    # Print using safe encode/decode to avoid console crashes
                    safe_line = lines[k].encode('utf-8', errors='replace').decode('utf-8')
                    print(f"  {k}: {safe_line}")
                print("-" * 40)

if __name__ == "__main__":
    main()
