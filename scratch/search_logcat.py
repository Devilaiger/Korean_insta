import re

def main():
    target_words = ["sometv", "seoul", "plugin"]
    patterns = [re.compile(w, re.IGNORECASE) for w in target_words]
    
    output_lines = []
    with open("scratch/app_logcat.txt", "r", encoding="utf-8", errors="replace") as f:
        for i, line in enumerate(f):
            for pattern in patterns:
                if pattern.search(line):
                    output_lines.append(f"Line {i+1}: {line.strip()}")
                    break
                    
    with open("scratch/search_results.txt", "w", encoding="utf-8") as out:
        for line in output_lines:
            out.write(line + "\n")
            
    print(f"Successfully wrote {len(output_lines)} matching lines to scratch/search_results.txt")

if __name__ == "__main__":
    main()
