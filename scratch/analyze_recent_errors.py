import subprocess

def main():
    print("Dumping logcat...")
    # Fetch last 5000 lines of logcat
    logcat = subprocess.run(["adb", "logcat", "-d", "-t", "5000"], capture_output=True, text=True, errors="replace").stdout
    
    # Filter for relevant PIDs or exceptions
    keywords = ["Exception", "Error", "fail", "null", "loadLinks", "DramaFiles"]
    lines = logcat.splitlines()
    print(f"Total lines: {len(lines)}")
    
    print("\n--- RELEVANT LOGCAT ENTRIES ---")
    for line in lines:
        # Check if line has seoulentertainment
        if "seoulentertainment" in line.lower() or any(kw in line for kw in ["loadLinks", "DramaFiles"]):
            if "DataStore" not in line: # exclude datastore noise
                print(line)

if __name__ == "__main__":
    main()
