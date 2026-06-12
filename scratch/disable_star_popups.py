import os

def disable_show_popup(content):
    idx = content.find("fun showStarPopupIfNeeded")
    if idx == -1:
        return None
    brace_idx = content.find("{", idx)
    if brace_idx == -1:
        return None
    
    count = 1
    i = brace_idx + 1
    while i < len(content) and count > 0:
        if content[i] == '{':
            count += 1
        elif content[i] == '}':
            count -= 1
        i += 1
    
    if count == 0:
        new_content = content[:brace_idx + 1] + "\n        // Disabled popup\n    " + content[i - 1:]
        return new_content
    return None

def main():
    root_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
    modified_count = 0
    skipped_count = 0
    
    for dirpath, dirnames, filenames in os.walk(root_dir):
        for filename in filenames:
            if filename == "StarPopupHelper.kt":
                filepath = os.path.join(dirpath, filename)
                with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                    content = f.read()
                
                new_content = disable_show_popup(content)
                if new_content and new_content != content:
                    with open(filepath, "w", encoding="utf-8") as f:
                        f.write(new_content)
                    print(f"[MODIFIED] {os.path.relpath(filepath, root_dir)}")
                    modified_count += 1
                else:
                    print(f"[SKIPPED/ALREADY_DONE] {os.path.relpath(filepath, root_dir)}")
                    skipped_count += 1
                    
    print(f"\nDone. Modified: {modified_count}, Skipped: {skipped_count}")

if __name__ == "__main__":
    main()
