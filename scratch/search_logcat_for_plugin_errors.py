def main():
    log_path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt"
    try:
        count = 0
        with open(log_path, 'r', encoding='utf-8', errors='ignore') as f:
            for line in f:
                ll = line.lower()
                if "plugin" in ll and ("error" in ll or "exception" in ll or "fail" in ll or "skip" in ll or "invalid" in ll or "moviebox" in ll or "cncverse" in ll):
                    print(line.strip())
                    count += 1
                    if count >= 200:
                        print("... truncated ...")
                        break
        print(f"\nTotal lines printed: {count}")
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
