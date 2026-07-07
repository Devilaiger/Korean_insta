import re

path = r"Server_for_Korean_insta\MovieLinkBDProvider\src\main\kotlin\com\cncverse\MovieLinkBDProvider.kt"
with open(path, "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Let's find the corrupted block using a regex or clean string search
corrupted_pattern = re.compile(
    r"\} catch \(_: Exception\) \{ \}referer = getWatchUrl,[\s\S]+?\} catch \(_: Exception\) \{ \}\s+\}"
)

if corrupted_pattern.search(content):
    print("Found corrupted block!")
    new_content = corrupted_pattern.sub("} catch (_: Exception) { }\n    }", content)
    with open(path, "w", encoding="utf-8") as f:
        f.write(new_content)
    print("Corrupted block successfully replaced!")
else:
    print("Corrupted block not found by regex. Let's do a literal search.")
    # Alternate exact search
    target = "} catch (_: Exception) { }referer = getWatchUrl,"
    idx = content.find(target)
    if idx != -1:
        print(f"Found '{target}' at index {idx}")
        # Find the end helper which is fun extractQualityLabel
        end_idx = content.find("private fun extractQualityLabel", idx)
        if end_idx != -1:
            # We want to replace from idx to just before private fun extractQualityLabel
            # Let's search backwards from end_idx for a closing bracket }
            bracket_idx = content.rfind("}", idx, end_idx)
            if bracket_idx != -1:
                # We replace from idx to bracket_idx + 1
                to_replace = content[idx:bracket_idx + 1]
                new_content = content.replace(to_replace, "} catch (_: Exception) { }\n    }")
                with open(path, "w", encoding="utf-8") as f:
                    f.write(new_content)
                print("Literal index block successfully replaced!")
            else:
                print("Could not find closing bracket }")
        else:
            print("Could not find private fun extractQualityLabel")
    else:
        print("Literal target not found.")
