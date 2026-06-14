try:
    with open("scratch/pid_8502_logcat.txt", "r", encoding="utf-8", errors="ignore") as f:
        lines = f.readlines()
    print(f"Read {len(lines)} lines from pid_8502_logcat.txt")
    start = 3680
    end = 3750
    for idx in range(start, min(end, len(lines))):
        print(f"{idx+1}: {lines[idx].strip()}")
except Exception as e:
    print(f"Error: {e}")
