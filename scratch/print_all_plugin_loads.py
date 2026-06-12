import re

def main():
    logpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\pid_23177_logcat.txt"
    outpath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\loaded_plugins.txt"
    try:
        with open(logpath, 'r', encoding='utf-8', errors='ignore') as f:
            content = f.read()
    except Exception as e:
        print(f"Error reading file: {e}")
        return

    lines = content.splitlines()
    with open(outpath, 'w', encoding='utf-8') as out:
        out.write("=== PluginManager Loading Logs ===\n")
        for i, line in enumerate(lines):
            if "PluginManager" in line and "Loading plugin" in line:
                out.write(f"{i+1}: {line}\n")
    print(f"Successfully wrote plugin loads to {outpath}")

if __name__ == "__main__":
    main()
