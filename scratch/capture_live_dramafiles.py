import subprocess
import sys
import re

def get_pid():
    try:
        res = subprocess.run(["adb", "shell", "pidof", "com.seoulentertainment.app.prerelease.debug"], capture_output=True, text=True)
        return res.stdout.strip()
    except Exception:
        return ""

def main():
    pid = get_pid()
    if not pid:
        pid = "6779" # Fallback
    print(f"Starting real-time DramaFiles logcat capture for PID {pid}...")
    
    # Run adb logcat as a subprocess
    process = subprocess.Popen(
        ["adb", "logcat", "-v", "time"],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        errors="ignore"
    )
    
    interesting_patterns = [
        re.compile(r"dramafiles", re.IGNORECASE),
        re.compile(r"loadlinks", re.IGNORECASE),
        re.compile(r"exoplayer", re.IGNORECASE),
        re.compile(r"exception", re.IGNORECASE),
        re.compile(r"error", re.IGNORECASE),
        re.compile(r"fail", re.IGNORECASE),
        re.compile(r"seoulentertainment", re.IGNORECASE),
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
            
            if has_pattern or is_pid:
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
