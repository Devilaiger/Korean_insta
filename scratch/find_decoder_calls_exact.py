import re

with open("c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js", "r", encoding="utf-8") as f:
    js = f.read()

# Let's locate "function kl(){const n="
idx = js.find("function kl(){const n=")
if idx != -1:
    # Find the matching closing bracket or semicolon
    # Array starts with "["
    start_array = js.find("[", idx)
    # Let's match square brackets
    bracket_count = 0
    end_array = -1
    for i in range(start_array, len(js)):
        if js[i] == '[':
            bracket_count += 1
        elif js[i] == ']':
            bracket_count -= 1
            if bracket_count == 0:
                end_array = i
                break
                
    if end_array != -1:
        array_slice = js[start_array:end_array+1]
        # Let's write array parser
        import ast
        try:
            arr = ast.literal_eval(array_slice)
            print(f"Parsed array of size: {len(arr)}")
            target = "/api/v1/info?id="
            if target in arr:
                val_idx = arr.index(target)
                print("Found target index:", val_idx)
                actual_val = val_idx + 343
                print("ue argument:", actual_val)
                
                # Let's search for this value in the JS!
                # It could be `ue(actual_val)` or `ue(0x...)` or even just inside some assignments
                # Since the JS might be minified, let's search for the string "ue(actual_val" or "ue(hex_val"
                patterns = [
                    rf'ue\({actual_val}\)',
                    rf'ue\({hex(actual_val)}\)',
                    rf'ue\({hex(actual_val).upper()}\)',
                    rf'ue\(0x0*{hex(actual_val)[2:]}\)',
                    rf'ue\(0x0*{hex(actual_val)[2:].upper()}\)',
                ]
                for pat in patterns:
                    matches = list(re.finditer(pat, js))
                    print(f"Pattern {pat} matches count: {len(matches)}")
                    for m in matches:
                        pos = m.start()
                        print(f"  Match at {pos}:")
                        print(js[max(0, pos - 200):pos + 800])
                        print("-" * 40)
            else:
                print("Target not in array")
        except Exception as e:
            print("Failed to parse:", e)
else:
    print("Could not find function kl()")
