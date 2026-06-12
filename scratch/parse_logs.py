import subprocess
import re

def main():
    print("Running adb logcat...")
    try:
        # Fetch the last 4000 lines from logcat
        result = subprocess.run(["adb", "logcat", "-d", "-t", "4000"], capture_output=True, text=True, errors="replace")
        lines = result.stdout.splitlines()
    except Exception as e:
        print(f"Error running adb logcat: {e}")
        return

    print(f"Total lines fetched: {len(lines)}")

    interesting_patterns = [
        re.compile(r"seoulentertainment", re.IGNORECASE),
        re.compile(r"PlayViewGen", re.IGNORECASE),
        re.compile(r"ExtractorLink", re.IGNORECASE),
        re.compile(r"SomeTV", re.IGNORECASE),
        re.compile(r"Kisskh", re.IGNORECASE),
        re.compile(r"goodstream", re.IGNORECASE),
        re.compile(r"webview", re.IGNORECASE),
        re.compile(r"System.err", re.IGNORECASE),
        re.compile(r"System.out", re.IGNORECASE),
        re.compile(r"Exception", re.IGNORECASE),
    ]

    matched_lines = []
    for i, line in enumerate(lines):
        for pattern in interesting_patterns:
            if pattern.search(line):
                matched_lines.append(line.strip())
                break

    print(f"Matched lines: {len(matched_lines)}")
    # Print the last 150 matched lines
    for line in matched_lines[-150:]:
        print(line)

if __name__ == "__main__":
    main()

