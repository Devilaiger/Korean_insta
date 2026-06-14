import os

def main():
    filepath = "scratch/castle_play_error.log"
    # Try reading as UTF-16
    try:
        with open(filepath, "r", encoding="utf-16") as f:
            content = f.read()
    except Exception as e:
        print(f"Failed to read as UTF-16: {e}")
        try:
            with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                content = f.read()
        except Exception as e2:
            print(f"Failed to read as UTF-8: {e2}")
            return

    lines = content.splitlines()
    print(f"Successfully read {len(lines)} lines")
    
    # Print the first 20 lines to see if they look normal
    print("--- First 20 lines ---")
    for i in range(min(20, len(lines))):
        print(lines[i])
    print("----------------------")

    matched = []
    for idx, line in enumerate(lines):
        if any(k in line for k in ["PlayViewGen", "RepoLinkGenerator", "loadLinks", "System.err", "cncverse", "exception", "NoSuchMethod", "ClassCast"]):
            matched.append((idx+1, line.strip()))

    print(f"\nFound {len(matched)} matches:")
    for idx, line in matched[:100]:
        print(f"{idx}: {line}")
    if len(matched) > 100:
        print(f"... and {len(matched) - 100} more matches")

if __name__ == "__main__":
    main()
