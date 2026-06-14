with open("scratch/castle_play_error.log", "r", encoding="utf-8", errors="ignore") as f:
    lines = f.readlines()

print(f"Read {len(lines)} lines from castle_play_error.log")
for idx, line in enumerate(lines):
    # Print lines that mention cncverse, CastleTv, error, or exception
    if "cncverse" in line.lower() or "castletv" in line.lower() or "exception" in line.lower() or "error" in line.lower() or "fatal" in line.lower():
        print(f"{idx+1}: {line.strip()}")
