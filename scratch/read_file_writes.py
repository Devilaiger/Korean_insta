import json

def scan_file(path):
    print(f"\n--- Scanning {path} ---")
    try:
        with open(path, "r", encoding="utf-8", errors="replace") as f:
            lines = f.readlines()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    print(f"Total lines: {len(lines)}")
    for line in lines:
        try:
            data = json.loads(line)
            tool_calls = data.get("tool_calls")
            if tool_calls:
                for tc in tool_calls:
                    name = tc.get("name")
                    if name in ("replace_file_content", "write_to_file", "multi_replace_file_content"):
                        args = tc.get("arguments") or tc.get("args") or {}
                        target = args.get("TargetFile") or args.get("Target")
                        print(f"Step {data.get('step_index')}: {name} -> {target}")
        except Exception as e:
            pass

def main():
    scan_file(r"C:\Users\Anurag\.gemini\antigravity-ide\brain\f2fc5ec2-acc8-4c45-835d-8ecdf925bd30\.system_generated\logs\transcript.jsonl")
    scan_file(r"C:\Users\Anurag\.gemini\antigravity-ide\brain\73846be0-0825-4238-8cfe-3542e610e154\.system_generated\logs\transcript.jsonl")

if __name__ == "__main__":
    main()

