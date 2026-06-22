import sys
import io
import subprocess

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def main():
    print("Dumping logcat for exceptions...")
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "8000"], capture_output=True, text=True, errors="replace").stdout
    lines = logcat.splitlines()
    
    in_stacktrace = False
    stacktrace_lines = []
    
    for idx, line in enumerate(lines):
        if "Exception" in line or "Error" in line or "java.lang" in line or "at com.seoulentertainment" in line or in_stacktrace:
            if "at " in line or "Caused by:" in line or "Exception" in line or "Error" in line:
                in_stacktrace = True
                stacktrace_lines.append((idx, line))
            else:
                if in_stacktrace:
                    in_stacktrace = False
                    # Print the stacktrace
                    print(f"\n--- Stacktrace ending at line {idx} ---")
                    for s_idx, s_line in stacktrace_lines[-15:]: # print last 15 lines of this stacktrace
                        print(f"{s_idx}: {s_line}")
                    print("-" * 50)
                    stacktrace_lines = []

if __name__ == "__main__":
    main()
