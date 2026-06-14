with open("scratch/castle_play_error.log", "r", encoding="utf-8", errors="ignore") as f:
    lines = f.readlines()

print(f"Read {len(lines)} lines from castle_play_error.log")
matched = []
for idx, line in enumerate(lines):
    if any(k in line for k in ["PlayViewGen", "RepoLinkGenerator", "loadLinks", "System.err"]):
        matched.append((idx+1, line.strip()))

print(f"Found {len(matched)} matches:")
for idx, line in matched:
    print(f"{idx}: {line}")
