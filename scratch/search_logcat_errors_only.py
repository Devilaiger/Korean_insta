def main():
    log_paths = [
        r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt",
        r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\app_logcat.txt",
        r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\captured_live_logs.txt"
    ]
    
    for log_path in log_paths:
        print(f"\nScanning: {log_path}")
        try:
            count = 0
            with open(log_path, 'r', encoding='utf-8', errors='ignore') as f:
                for line in f:
                    ll = line.lower()
                    if ("moviebox" in ll or "cncverse" in ll) and ("exception" in ll or "error" in ll or "fail" in ll or "skip" in ll or "invalid" in ll or "warn" in ll or "cannot" in ll or "could not" in ll or "system.err" in ll):
                        print(line.strip())
                        count += 1
                        if count >= 100:
                            print("... truncated ...")
                            break
            print(f"Total lines printed: {count}")
        except Exception as e:
            print(f"Error: {e}")

if __name__ == "__main__":
    main()
