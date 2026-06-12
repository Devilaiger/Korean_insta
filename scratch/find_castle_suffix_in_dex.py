import zipfile
import struct
import io
import requests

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

def main():
    url = "https://raw.githubusercontent.com/NivinCNC/CNCVerse-Cloud-Stream-Extension/builds/CastleTvProvider.cs3"
    r = requests.get(url)
    if r.status_code != 200:
        print("Failed to download, status:", r.status_code)
        return
        
    z = zipfile.ZipFile(io.BytesIO(r.content))
    dex_data = z.read("classes.dex")
    
    # Parse DEX header
    string_ids_size = struct.unpack("<I", dex_data[56:60])[0]
    string_ids_off = struct.unpack("<I", dex_data[60:64])[0]
    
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
        
    # We want to look for any string that could be the value of CASTLE_SUFFIX
    # Suffixes are usually alphanumeric strings or hashes. Let's print all strings of length between 1 and 40
    # that don't start with L (class names), aren't method names (don't contain < or $ or ()), and aren't numbers
    candidates = []
    for s in strings:
        if len(s) > 0 and len(s) < 50:
            # check if class name or descriptor
            if s.startswith("L") and s.endswith(";"):
                continue
            if s.startswith("[L"):
                continue
            if "(" in s or ")" in s or "<" in s or ">" in s or "$" in s:
                continue
            if s.replace(".", "").isdigit():
                continue
            candidates.append(s)
            
    print("Candidates for CASTLE_SUFFIX or keys:")
    for c in sorted(list(set(candidates))):
        print(f"  {repr(c)}")
            
if __name__ == "__main__":
    main()
