import os

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\app_logcat.txt"
    if not os.path.exists(logpath):
        print("Log file not found.")
        return
        
    print(f"Reading {logpath}...")
    with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
        lines = f.readlines()
        
    pid_lines = [line.strip() for line in lines if "22255" in line]
    print(f"Found {len(pid_lines)} lines with PID 22255.")
    for line in pid_lines[-100:]:
        print(line)

if __name__ == "__main__":
    main()
