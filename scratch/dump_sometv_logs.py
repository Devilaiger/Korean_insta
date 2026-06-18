import subprocess
device = "adb-ZD222HL8CG-FdK2Jo._adb-tls-connect._tcp"
res = subprocess.run(["adb", "-s", device, "logcat", "-d"], capture_output=True)
stdout = res.stdout.decode('utf-8', errors='replace')
lines = stdout.splitlines()
# filter for 23937 or SomeTV or Plugin or error or exception
relevant = []
for line in lines:
    if "23937" in line or "sometv" in line.lower() or "plugin" in line.lower() or "exception" in line.lower() or "failed" in line.lower():
        relevant.append(line)

print(f"Total lines: {len(lines)}")
print(f"Relevant lines: {len(relevant)}")
with open("scratch/filtered_sometv_logs.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(relevant))

print("Last 100 relevant lines:")
for l in relevant[-100:]:
    print(l)
