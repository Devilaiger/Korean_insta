import os

decomp_dir = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\9616a2c4-0052-4ace-b408-f18b88c1510b\scratch\decompiled"
for root, dirs, files in os.walk(decomp_dir):
    java_files = [f for f in files if f.endswith(".java") or f.endswith(".kt")]
    if java_files:
        print(f"Directory: {root.replace(decomp_dir, '')}")
        for j in java_files:
            print(f"  - {j} ({os.path.getsize(os.path.join(root, j))} bytes)")
