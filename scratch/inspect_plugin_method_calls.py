import zipfile
import struct
import os
import sys

# Set standard output encoding to utf-8 if possible
try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    pass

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

def parse_parameters(dex_data, param_off, types):
    if param_off == 0:
        return []
    size = struct.unpack("<I", dex_data[param_off : param_off + 4])[0]
    params = []
    for i in range(size):
        type_idx = struct.unpack("<H", dex_data[param_off + 4 + i*2 : param_off + 6 + i*2])[0]
        params.append(types[type_idx])
    return params

def safe_str(s):
    return s.encode('ascii', errors='replace').decode('ascii')

def inspect_plugin_calls(filepath):
    basename = safe_str(os.path.basename(filepath))
    print(f"Inspecting method references in plugin: {basename}")
    try:
        with zipfile.ZipFile(filepath, 'r') as z:
            dex_data = z.read("classes.dex")
    except Exception as e:
        print(f"  Error reading {filepath}: {e}")
        return
        
    # Parse DEX header
    string_ids_size = struct.unpack("<I", dex_data[56:60])[0]
    string_ids_off = struct.unpack("<I", dex_data[60:64])[0]
    type_ids_size = struct.unpack("<I", dex_data[64:68])[0]
    type_ids_off = struct.unpack("<I", dex_data[68:72])[0]
    proto_ids_size = struct.unpack("<I", dex_data[72:76])[0]
    proto_ids_off = struct.unpack("<I", dex_data[76:80])[0]
    method_ids_size = struct.unpack("<I", dex_data[88:92])[0]
    method_ids_off = struct.unpack("<I", dex_data[92:96])[0]
    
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
        
    # Read prototype descriptions
    protos = []
    for i in range(proto_ids_size):
        proto_off = proto_ids_off + i * 12
        shorty_idx = struct.unpack("<I", dex_data[proto_off : proto_off + 4])[0]
        return_type_idx = struct.unpack("<I", dex_data[proto_off + 4 : proto_off + 8])[0]
        param_off = struct.unpack("<I", dex_data[proto_off + 8 : proto_off + 12])[0]
        param_types = parse_parameters(dex_data, param_off, types)
        protos.append((types[return_type_idx], param_types))

    # Read method IDs and look for references to newMovieLoadResponse, etc.
    for i in range(method_ids_size):
        method_off = method_ids_off + i * 8
        class_idx = struct.unpack("<H", dex_data[method_off : method_off + 2])[0]
        proto_idx = struct.unpack("<H", dex_data[method_off + 2 : method_off + 4])[0]
        name_idx = struct.unpack("<I", dex_data[method_off + 4 : method_off + 8])[0]
        
        class_owner = types[class_idx]
        method_name = strings[name_idx]
        proto = protos[proto_idx]
        
        if 'newMovieLoadResponse' in method_name or 'newTvSeriesLoadResponse' in method_name or 'newEpisode' in method_name or 'newAnimeLoadResponse' in method_name:
            c_owner = safe_str(class_owner)
            m_name = safe_str(method_name)
            ret_type = safe_str(proto[0])
            params = [safe_str(p) for p in proto[1]]
            print(f"  Ref: {c_owner} -> {m_name} (params: {params} -> return: {ret_type})")

def main():
    plugin_dir = r"app/src/main/assets/plugins"
    for filename in os.listdir(plugin_dir):
        if filename.endswith(".cs3"):
            filepath = os.path.join(plugin_dir, filename)
            inspect_plugin_calls(filepath)

if __name__ == "__main__":
    main()
