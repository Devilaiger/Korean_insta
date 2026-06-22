with open("c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js", "r", encoding="utf-8") as f:
    js = f.read()

# Let's search for "/api/v1/info?id="
target_str = "/api/v1/info?id="
pos = js.find(target_str)
print(f"Position of target string: {pos}")

# Since the string is in a large array, let's find the start of the array
# We can scan backwards from pos for a square bracket or variable assignment
array_start = js.rfind('[', 0, pos)
array_end = js.find(']', pos)
print(f"Array bounds: {array_start} to {array_end}")

# Let's extract the array elements
array_slice = js[array_start:array_end+1]
import json
try:
    # Try to parse it or clean it up to find the index of target_str
    # Let's just find the index of target_str in the list
    import ast
    str_list = ast.literal_eval(array_slice)
    target_idx = str_list.index(target_str)
    print(f"Index of target string in array: {target_idx}")
except Exception as e:
    print("Could not parse array with ast:", e)
    # Manual index finding by splitting by comma
    parts = array_slice.split(",")
    for idx, part in enumerate(parts):
        if target_str in part:
            print(f"Manual index of target string: {idx} (part: {part})")
            target_idx = idx

# Now let's search for references to this index in the JS file, 
# or search for the decoder function name.
# Often there's a function like `_0x23a1` or `a0_0x...`
# Let's search for the name of the array. The array is usually assigned to a variable or returned by a function.
# Let's look at what is immediately before `array_start`
print("Before array start (100 chars):")
print(repr(js[max(0, array_start - 100):array_start]))

# Let's search for the function that uses the array.
# Usually it's defined like: function _0x1a2b(e, t) { ... }
# Let's search for functions defined near the beginning of the file or scan for the string decoder pattern.
