import json

def main():
    path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\f2fc5ec2-acc8-4c45-835d-8ecdf925bd30\.system_generated\logs\transcript.jsonl"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        for line in f:
            try:
                data = json.loads(line)
                if data.get("step_index") == 3144: # Wait! The subagent has its own steps inside content.
                    content = data.get("content")
                    # Let's search inside the subagent's run logs
                    # The subagent's step 146 output is printed in content
                    if "Step 146" in content:
                        idx = content.find("Step 146")
                        print(content[idx:idx+2000])
                        break
            except Exception as e:
                pass

if __name__ == "__main__":
    main()
