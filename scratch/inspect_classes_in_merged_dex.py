import struct
import os

def read_uleb128(data, offset):
    result = 0
    shift = 0
    while True:
        byte = data[offset]
        offset += 1
        result |= (byte & 0x7f) << shift
        if (byte & 0x80) == 0:
            break
        shift += 7
    return result, offset

def inspect_dex(dex_path):
    print(f"\n--- Reading {dex_path} ---")
    with open(dex_path, 'rb') as f:
        dex_data = f.read()
        
    if len(dex_data) < 112:
        print("Invalid DEX file size")
        return
        
    # Parse DEX header
    string_ids_size = struct.unpack("<I", dex_data[56:60])[0]
    string_ids_off = struct.unpack("<I", dex_data[60:64])[0]
    type_ids_size = struct.unpack("<I", dex_data[64:68])[0]
    type_ids_off = struct.unpack("<I", dex_data[68:72])[0]
    class_defs_size = struct.unpack("<I", dex_data[96:100])[0]
    class_defs_off = struct.unpack("<I", dex_data[100:104])[0]
    
    # Read string table
    strings = []
    for i in range(string_ids_size):
        off = struct.unpack("<I", dex_data[string_ids_off + i*4 : string_ids_off + (i+1)*4])[0]
        utf16_size, data_off = read_uleb128(dex_data, off)
        end_off = data_off
        while dex_data[end_off] != 0:
            end_off += 1
        string_bytes = dex_data[data_off:end_off]
        strings.append(string_bytes.decode("utf-8", errors="ignore"))
        
    # Read types
    types = []
    for i in range(type_ids_size):
        descriptor_idx = struct.unpack("<I", dex_data[type_ids_off + i*4 : type_ids_off + (i+1)*4])[0]
        types.append(strings[descriptor_idx])
        
    # Read class definitions
    print(f"Total classes defined: {class_defs_size}")
    for i in range(class_defs_size):
        class_def_off = class_defs_off + i * 32
        class_idx = struct.unpack("<I", dex_data[class_def_off : class_def_off + 4])[0]
        class_name = types[class_idx]
        if 'cloudstream' in class_name.lower():
            print(f"  Class: {class_name}")

if __name__ == "__main__":
    inspect_dex(r".\app\build\intermediates\dex\prereleaseDebug\mergeProjectDexPrereleaseDebug\6\classes.dex")
