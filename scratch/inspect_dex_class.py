import zipfile
import struct
import os

dex_path = r"Server_for_Korean_insta/Tamilblasters/build/Tamilblasters.cs3"
if not os.path.exists(dex_path):
    # Try the assets path
    dex_path = r"app/src/main/assets/plugins/Tamilblasters.cs3"

print(f"Reading {dex_path}...")
z = zipfile.ZipFile(dex_path)
dex_data = z.read("classes.dex")

# Parse DEX header
magic = dex_data[0:8]
checksum = struct.unpack("<I", dex_data[8:12])[0]
signature = dex_data[12:32]
file_size = struct.unpack("<I", dex_data[32:36])[0]
header_size = struct.unpack("<I", dex_data[36:40])[0]
endian_tag = struct.unpack("<I", dex_data[40:44])[0]
link_size = struct.unpack("<I", dex_data[44:48])[0]
link_off = struct.unpack("<I", dex_data[48:52])[0]
map_off = struct.unpack("<I", dex_data[52:56])[0]
string_ids_size = struct.unpack("<I", dex_data[56:60])[0]
string_ids_off = struct.unpack("<I", dex_data[60:64])[0]
type_ids_size = struct.unpack("<I", dex_data[64:68])[0]
type_ids_off = struct.unpack("<I", dex_data[68:72])[0]
proto_ids_size = struct.unpack("<I", dex_data[72:76])[0]
proto_ids_off = struct.unpack("<I", dex_data[76:80])[0]
field_ids_size = struct.unpack("<I", dex_data[80:84])[0]
field_ids_off = struct.unpack("<I", dex_data[84:88])[0]
method_ids_size = struct.unpack("<I", dex_data[88:92])[0]
method_ids_off = struct.unpack("<I", dex_data[92:96])[0]
class_defs_size = struct.unpack("<I", dex_data[96:100])[0]
class_defs_off = struct.unpack("<I", dex_data[100:104])[0]

print(f"String IDs: {string_ids_size} at {string_ids_off}")
print(f"Type IDs: {type_ids_size} at {type_ids_off}")
print(f"Class Defs: {class_defs_size} at {class_defs_off}")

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

# Read string table
strings = []
for i in range(string_ids_size):
    off = struct.unpack("<I", dex_data[string_ids_off + i*4 : string_ids_off + (i+1)*4])[0]
    # Read uleb128 size
    utf16_size, data_off = read_uleb128(dex_data, off)
    # Read null-terminated string bytes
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
print("\nClasses defined in this DEX:")
for i in range(class_defs_size):
    class_def_off = class_defs_off + i * 32
    class_idx = struct.unpack("<I", dex_data[class_def_off : class_def_off + 4])[0]
    access_flags = struct.unpack("<I", dex_data[class_def_off + 4 : class_def_off + 8])[0]
    superclass_idx = struct.unpack("<I", dex_data[class_def_off + 8 : class_def_off + 12])[0]
    
    class_name = types[class_idx]
    superclass_name = types[superclass_idx] if superclass_idx != 0xffffffff else "None"
    
    print(f"  Class: {class_name}")
    print(f"    Superclass: {superclass_name}")
