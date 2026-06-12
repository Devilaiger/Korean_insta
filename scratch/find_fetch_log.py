def main():
    path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\f2fc5ec2-acc8-4c45-835d-8ecdf925bd30\.system_generated\logs\transcript.jsonl"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        for i, line in enumerate(f):
            if "FETCH_" in line or "Console logs" in line or "FETCH_SUCCESS" in line or "FETCH_ERROR" in line:
                print(f"Line {i+1}: {line[:300].strip()}")

if __name__ == "__main__":
    main()
