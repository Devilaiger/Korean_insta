import zipfile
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

def inspect_plugin_dex(filepath):
    print(f"Inspecting plugin: {filepath}")
    with zipfile.ZipFile(filepath, 'r') as z:
        dex_data = z.read("classes.dex")
        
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
    defined = []
    for i in range(class_defs_size):
        class_def_off = class_defs_off + i * 32
        class_idx = struct.unpack("<I", dex_data[class_def_off : class_def_off + 4])[0]
        defined.append(types[class_idx])
        
    print(f"Total defined classes: {len(defined)}")
    for d in defined:
        if 'com/lagradost' in d or 'com/seoul' in d:
            print(f"  Defined: {d}")

if __name__ == "__main__":
    inspect_plugin_dex(r"app/src/main/assets/plugins/CastleTvProvider.cs3")
