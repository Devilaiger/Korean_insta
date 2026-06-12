import os

root = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
for dirpath, dirnames, filenames in os.walk(root):
    for filename in filenames:
        if filename.endswith((".gradle", ".kts", ".properties", ".xml", ".kt", ".java")):
            filepath = os.path.join(dirpath, filename)
            try:
                with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                    content = f.read()
                    if "CASTLE_SUFFIX" in content:
                        print(f"Found in: {os.path.relpath(filepath, root)}")
            except Exception as e:
                pass
