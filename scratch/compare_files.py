import difflib
import sys

def compare():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass
        
    with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta\CastleTvProvider\src\main\kotlin\com\cncverse\CastleTvProvider.kt", "r", encoding="utf-8-sig") as f1:
        local_lines = f1.readlines()
    with open(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\CastleTvProvider_upstream.kt", "r", encoding="utf-8-sig") as f2:
        upstream_lines = f2.readlines()

    diff = difflib.unified_diff(
        local_lines, upstream_lines,
        fromfile="local", tofile="upstream",
        n=3
    )
    
    diff_lines = list(diff)
    print(f"Total diff lines: {len(diff_lines)}")
    for line in diff_lines[:300]:
        sys.stdout.write(line)
    if len(diff_lines) > 300:
        print("\n... truncated ...")

if __name__ == "__main__":
    compare()
