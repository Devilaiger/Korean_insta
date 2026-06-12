import json

def main():
    path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\f2fc5ec2-acc8-4c45-835d-8ecdf925bd30\.system_generated\logs\transcript.jsonl"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        lines = f.readlines()
    
    print(f"Total lines: {len(lines)}")
    # Print the last 20 lines to see recent subagent events
    for line in lines[-20:]:
        try:
            data = json.loads(line)
            # Print type and a snippet of content
            content_str = str(data.get("content", ""))[:200]
            print(f"Step {data.get('step_index')}: Source={data.get('source')} Type={data.get('type')} Status={data.get('status')} ToolCalls={data.get('tool_calls')}")
            print(f"  Content: {content_str}")
        except Exception as e:
            print("Error parsing line:", e)

if __name__ == "__main__":
    main()
