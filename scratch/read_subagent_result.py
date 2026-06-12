import json

def main():
    path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\f2fc5ec2-acc8-4c45-835d-8ecdf925bd30\.system_generated\logs\transcript.jsonl"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        for line in f:
            try:
                data = json.loads(line)
                if data.get("step_index") == 3144:
                    print("--- Subagent Report ---")
                    print(data.get("content"))
                    print("-----------------------")
            except Exception as e:
                pass

if __name__ == "__main__":
    main()
