import os

def process_file(src_path, dest_path):
    print(f"Processing {src_path} -> {dest_path}")
    with open(src_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    def strip_function(code, func_sig):
        start_idx = code.find(func_sig)
        if start_idx == -1:
            print(f"Could not find function signature: {func_sig}")
            return code
        
        # Find first '{'
        brace_idx = code.find('{', start_idx)
        if brace_idx == -1:
            return code
        
        # Count braces to find the end of the body
        brace_count = 1
        i = brace_idx + 1
        while i < len(code) and brace_count > 0:
            if code[i] == '{':
                brace_count += 1
            elif code[i] == '}':
                brace_count -= 1
            i += 1
        
        # Replace the body with an empty one
        replacement = " {\n        // Disabled for safety/ad-free\n    }"
        code = code[:brace_idx] + replacement + code[i:]
        return code

    content = strip_function(content, "private fun showTelegramPopup()")
    content = strip_function(content, "private fun openInExternalBrowser(url: String)")
    content = strip_function(content, "private fun openInExternalBrowser(url: String?)")
    
    # Also strip any other openInExternalBrowser implementations
    content = strip_function(content, "fun openInExternalBrowser(url: String)")
    content = strip_function(content, "fun openInExternalBrowser(url: String?)")

    # Write to destination
    os.makedirs(os.path.dirname(dest_path), exist_ok=True)
    with open(dest_path, 'w', encoding='utf-8') as f:
        f.write(content)

# Process MovieBoxProvider
process_file(
    "c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/MovieBoxProvider_official.kt",
    "c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/Server_for_Korean_insta/MovieBoxProvider/src/main/kotlin/com/cncverse/MovieBoxProvider.kt"
)

# Process MovieBoxProviderIN
process_file(
    "c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/MovieBoxProviderIN_official.kt",
    "c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/Server_for_Korean_insta/MovieBoxProviderIN/src/main/kotlin/com/cncverse/MovieBoxProviderIN.kt"
)

# Process MovieLinkBDProvider
process_file(
    "c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/MovieLinkBDProvider_official.kt",
    "c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/Server_for_Korean_insta/MovieLinkBDProvider/src/main/kotlin/com/cncverse/MovieLinkBDProvider.kt"
)

print("Done processing files!")
