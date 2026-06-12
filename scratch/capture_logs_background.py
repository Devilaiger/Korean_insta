import subprocess
import sys
import re

def main():
    pid = "24774"
    if len(sys.argv) > 1:
        pid = sys.argv[1]
        
    print(f"Starting real-time logcat capture for PID {pid}...")
    
    # Run adb logcat as a subprocess
    process = subprocess.Popen(
        ["adb", "logcat", "-v", "time"],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        errors="ignore"
    )
    
    interesting_patterns = [
        re.compile(r"Castle", re.IGNORECASE),
        re.compile(r"cncverse", re.IGNORECASE),
        re.compile(r"CastleTvSearch", re.IGNORECASE),
        re.compile(r"Exception", re.IGNORECASE),
        re.compile(r"ClassCastException", re.IGNORECASE),
    ]
    
    outfile = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\captured_live_logs.txt"
    try:
        with open(outfile, "w", encoding="utf-8") as f:
            f.write(f"=== Capture started for PID {pid} ===\n")
            
        while True:
            line = process.stdout.readline()
            if not line:
                break
                
            is_pid = pid in line
            has_pattern = any(pat.search(line) for pat in interesting_patterns)
            
            if has_pattern or (is_pid and ("exception" in line.lower() or "error" in line.lower() or "fail" in line.lower() or "search" in line.lower() or "plugin" in line.lower())):
                # Write to console and file
                print(line.strip())
                sys.stdout.flush()
                with open(outfile, "a", encoding="utf-8") as f:
                    f.write(line)
    except KeyboardInterrupt:
        print("Capture stopped by user.")
    except Exception as e:
        print(f"Error during capture: {e}")
    finally:
        process.terminate()

if __name__ == "__main__":
    main()
