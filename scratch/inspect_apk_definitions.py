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

def check_dex_definitions(apk_path):
    if not os.path.exists(apk_path):
        print("APK not found")
        return
        
    print(f"Checking DEX definitions in {apk_path}...")
    with zipfile.ZipFile(apk_path, 'r') as z:
        for name in z.namelist():
            if name.endswith('.dex'):
                dex_data = z.read(name)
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
                    
                # Check definitions
                defined_classes = []
                for i in range(class_defs_size):
                    class_def_off = class_defs_off + i * 32
                    class_idx = struct.unpack("<I", dex_data[class_def_off : class_def_off + 4])[0]
                    defined_classes.append(types[class_idx])
                    
                target_class = 'Lcom/lagradost/cloudstream3/MovieSearchResponse;'
                target_tvseries = 'Lcom/lagradost/cloudstream3/TvSeriesSearchResponse;'
                
                has_movie = target_class in defined_classes
                has_tvseries = target_tvseries in defined_classes
                
                if has_movie or has_tvseries:
                    print(f"  {name} DEFINES:")
                    if has_movie:
                        print(f"    - MovieSearchResponse")
                    if has_tvseries:
                        print(f"    - TvSeriesSearchResponse")

if __name__ == "__main__":
    check_dex_definitions(r'.\app\build\outputs\apk\prerelease\debug\app-prerelease-debug.apk')
