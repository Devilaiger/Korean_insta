import json

def main():
    path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\73846be0-0825-4238-8cfe-3542e610e154\.system_generated\logs\transcript.jsonl"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        for line in f:
            try:
                data = json.loads(line)
                step = data.get("step_index")
                if step in (129, 131):
                    print(f"\n=== Step {step} ===")
                    print(json.dumps(data, indent=2))
            except Exception as e:
                pass

if __name__ == "__main__":
    main()
