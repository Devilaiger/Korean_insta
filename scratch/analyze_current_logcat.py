import sys

def main():
    try:
        with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\current_logcat.txt", "r", encoding="utf-16", errors="ignore") as f:
            content = f.read()
    except Exception as e:
        print(f"Error: {e}")
        return

    lines = content.splitlines()
    print(f"Total lines: {len(lines)}")
    
    sometv_matches = []
    plugin_matches = []
    
    for i, line in enumerate(lines):
        if "sometv" in line.lower():
            sometv_matches.append((i+1, line))
        if "pluginmanager" in line.lower():
            plugin_matches.append((i+1, line))
            
    print(f"SomeTV matches: {len(sometv_matches)}")
    for idx, line in sometv_matches[:100]:
        print(f"{idx}: {line}")
        
    print(f"PluginManager matches: {len(plugin_matches)}")
    for idx, line in plugin_matches[:100]:
        print(f"{idx}: {line}")

if __name__ == "__main__":
    main()
