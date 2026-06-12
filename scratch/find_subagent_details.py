import json

def main():
    path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\f2fc5ec2-acc8-4c45-835d-8ecdf925bd30\.system_generated\logs\transcript.jsonl"
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        for i, line in enumerate(f):
            if "E68F67C0E2807A46F6CDA63F4D3190F7" in line:
                if "read_browser_page" in line or "READ_BROWSER_PAGE" in line or "DOM" in line:
                    print(f"Line {i+1} (length {len(line)}):")
                    # print first 1000 characters
                    print(line[:1000])
                    # search for any 403 or html or playlist content in it
                    if "403" in line:
                        print("FOUND 403 IN THIS LINE!")
                    if "Forbidden" in line:
                        print("FOUND Forbidden IN THIS LINE!")
                    if "EXTM3U" in line:
                        print("FOUND EXTM3U IN THIS LINE!")

if __name__ == "__main__":
    main()
