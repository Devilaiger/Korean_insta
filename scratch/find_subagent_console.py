def main():
    path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\f2fc5ec2-acc8-4c45-835d-8ecdf925bd30\.system_generated\logs\transcript.jsonl"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        for line in f:
            if "FETCH_SUCCESS" in line or "FETCH_ERROR" in line:
                print(line[:500])

if __name__ == "__main__":
    main()
