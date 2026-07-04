import json
import os

LOG_PATH = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\9616a2c4-0052-4ace-b408-f18b88c1510b\.system_generated\logs\transcript.jsonl"

try:
    with open(LOG_PATH, 'r', encoding='utf-8', errors='ignore') as f:
        lines = f.readlines()
        
    print(f"Total steps in transcript: {len(lines)}")
    for idx in range(len(lines)):
        line = lines[idx]
        obj = json.loads(line)
        step_idx = obj.get("step_index", 0)
        if 624 <= step_idx <= 627:
            print(f"\n--- Step {step_idx} (Source: {obj.get('source')}, Type: {obj.get('type')}) ---")
            print(json.dumps(obj, indent=2)[:3000])
except Exception as e:
    print("Error:", e)
