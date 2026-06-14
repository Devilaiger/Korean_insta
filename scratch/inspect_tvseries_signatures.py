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

def parse_parameters(dex_data, param_off, types):
    if param_off == 0:
        return []
    size = struct.unpack("<I", dex_data[param_off : param_off + 4])[0]
    params = []
    for i in range(size):
        type_idx = struct.unpack("<H", dex_data[param_off + 4 + i*2 : param_off + 6 + i*2])[0]
        params.append(types[type_idx])
    return params

def inspect_apk_dex_method_signatures(apk_path):
    if not os.path.exists(apk_path):
        print("APK not found")
        return
        
    print(f"Inspecting DEX method signatures in {apk_path}...")
    with zipfile.ZipFile(apk_path, 'r') as z:
        for name in z.namelist():
            if name.endswith('.dex'):
                dex_data = z.read(name)
                # Parse DEX header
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

                # Read method IDs
                methods = []
                for i in range(method_ids_size):
                    method_off = method_ids_off + i * 8
                    class_idx = struct.unpack("<H", dex_data[method_off : method_off + 2])[0]
                    proto_idx = struct.unpack("<H", dex_data[method_off + 2 : method_off + 4])[0]
                    name_idx = struct.unpack("<I", dex_data[method_off + 4 : method_off + 8])[0]
                    methods.append((types[class_idx], strings[name_idx], protos[proto_idx]))

                # Read class definitions
                for i in range(class_defs_size):
                    class_def_off = class_defs_off + i * 32
                    class_idx = struct.unpack("<I", dex_data[class_def_off : class_def_off + 4])[0]
                    class_name = types[class_idx]
                    
                    if class_name == 'Lcom/lagradost/cloudstream3/TvSeriesLoadResponse;':
                        print(f"\nFound class definition {class_name} in {name}:")
                        class_data_off = struct.unpack("<I", dex_data[class_def_off + 24 : class_def_off + 28])[0]
                        if class_data_off == 0:
                            print("  No class data")
                            continue
                            
                        # Parse class_data_item
                        static_fields_size, next_off = read_uleb128(dex_data, class_data_off)
                        instance_fields_size, next_off = read_uleb128(dex_data, next_off)
                        direct_methods_size, next_off = read_uleb128(dex_data, next_off)
                        virtual_methods_size, next_off = read_uleb128(dex_data, next_off)
                        
                        # Skip fields
                        for _ in range(static_fields_size):
                            field_idx_diff, next_off = read_uleb128(dex_data, next_off)
                            access_flags, next_off = read_uleb128(dex_data, next_off)
                        for _ in range(instance_fields_size):
                            field_idx_diff, next_off = read_uleb128(dex_data, next_off)
                            access_flags, next_off = read_uleb128(dex_data, next_off)
                            
                        # Parse direct methods
                        print("  Direct Methods:")
                        method_idx = 0
                        for _ in range(direct_methods_size):
                            method_idx_diff, next_off = read_uleb128(dex_data, next_off)
                            access_flags, next_off = read_uleb128(dex_data, next_off)
                            code_off, next_off = read_uleb128(dex_data, next_off)
                            method_idx += method_idx_diff
                            class_owner, method_name, proto = methods[method_idx]
                            print(f"    - {method_name} (params: {proto[1]} -> return: {proto[0]})")
                            
                        # Parse virtual methods
                        print("  Virtual Methods:")
                        method_idx = 0
                        for _ in range(virtual_methods_size):
                            method_idx_diff, next_off = read_uleb128(dex_data, next_off)
                            access_flags, next_off = read_uleb128(dex_data, next_off)
                            code_off, next_off = read_uleb128(dex_data, next_off)
                            method_idx += method_idx_diff
                            class_owner, method_name, proto = methods[method_idx]
                            if 'showstatus' in method_name.lower() or 'airing' in method_name.lower() or 'season' in method_name.lower():
                                print(f"    - {method_name} (params: {proto[1]} -> return: {proto[0]})")

if __name__ == "__main__":
    inspect_apk_dex_method_signatures(r'.\app\build\outputs\apk\prerelease\debug\app-prerelease-debug.apk')
