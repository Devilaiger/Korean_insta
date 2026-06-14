import os

def search_file(filepath, query, out):
    if not os.path.exists(filepath):
        return
    # Try reading as UTF-16
    try:
        with open(filepath, "r", encoding="utf-16") as f:
            content = f.read()
    except Exception:
        try:
            with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                content = f.read()
        except Exception:
            return

    lines = content.splitlines()
    matches = []
    for idx, line in enumerate(lines):
        if query.lower() in line.lower():
            matches.append((idx + 1, line.strip()))
    
    if matches:
        out.write(f"\n=== Matches in {filepath} for '{query}' ({len(matches)} matches) ===\n")
        for idx, line in matches:
            out.write(f"{idx}: {line}\n")

def main():
    files = [
        "scratch/captured_live_logs.txt",
        "scratch/full_logcat.txt",
        "scratch/current_logcat.txt",
        "scratch/app_logcat.txt",
        "scratch/logcat_output.txt",
        "scratch/castle_play_error.log",
        "scratch/play_logcat_utf8.txt"
    ]
    with open("scratch/search_results_pelis.txt", "w", encoding="utf-8") as out:
        for f in files:
            search_file(f, "Pelisplus", out)
            search_file(f, "embed69", out)
    print("Wrote results to scratch/search_results_pelis.txt")

if __name__ == "__main__":
    main()
