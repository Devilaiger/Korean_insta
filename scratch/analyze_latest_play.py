import subprocess
import sys

def main():
    print("Dumping logcat for analysis...")
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "6000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    start_idx = -1
    for idx, line in enumerate(lines):
        if "PlayViewGen" in line and "loadLinks" in line and "12:35:07" in line:
            start_idx = idx
            break
            
    if start_idx == -1:
        for idx in range(len(lines) - 1, -1, -1):
            if "PlayViewGen" in lines[idx] and "loadLinks" in lines[idx]:
                start_idx = idx
                break
                
    if start_idx == -1:
        print("Could not find any loadLinks call in logcat.")
        return
        
    print(f"\nPrinting logs starting from line {start_idx - 5} to {start_idx + 120}:")
    start = max(0, start_idx - 5)
    end = min(len(lines), start_idx + 120)
    for k in range(start, end):
        print(f"{k}: {lines[k]}")

if __name__ == "__main__":
    main()
