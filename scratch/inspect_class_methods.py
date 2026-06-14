import struct
import sys

def parse_class_file(file_path):
    with open(file_path, 'rb') as f:
        data = f.read()
    
    offset = 0
    magic = struct.unpack('>I', data[offset:offset+4])[0]
    offset += 4
    if magic != 0xCAFEBABE:
        print("Invalid magic number")
        return
        
    minor = struct.unpack('>H', data[offset:offset+2])[0]
    offset += 2
    major = struct.unpack('>H', data[offset:offset+2])[0]
    offset += 2
    
    cp_count = struct.unpack('>H', data[offset:offset+2])[0]
    offset += 2
    
    # Parse Constant Pool
    cp = [None] * cp_count
    i = 1
    while i < cp_count:
        tag = data[offset]
        offset += 1
        if tag == 1: # CONSTANT_Utf8
            length = struct.unpack('>H', data[offset:offset+2])[0]
            offset += 2
            val = data[offset:offset+length].decode('utf-8', errors='ignore')
            offset += length
            cp[i] = val
        elif tag in (3, 4): # CONSTANT_Integer, CONSTANT_Float
            offset += 4
            cp[i] = "number"
        elif tag in (5, 6): # CONSTANT_Long, CONSTANT_Double
            offset += 8
            cp[i] = "number_long"
            i += 1 # takes two entries
        elif tag in (7, 8): # CONSTANT_Class, CONSTANT_String
            cp[i] = struct.unpack('>H', data[offset:offset+2])[0]
            offset += 2
        elif tag in (9, 10, 11, 12): # Ref types & NameAndType
            cp[i] = struct.unpack('>HH', data[offset:offset+4])
            offset += 4
        elif tag == 15: # MethodHandle
            offset += 3
            cp[i] = "method_handle"
        elif tag == 16: # MethodType
            offset += 2
            cp[i] = "method_type"
        elif tag == 18: # InvokeDynamic
            offset += 4
            cp[i] = "invoke_dynamic"
        else:
            # Other tag types not needed for basic parsing
            pass
        i += 1
        
    # Skip access_flags, this_class, super_class
    offset += 6
    
    # Interfaces
    interfaces_count = struct.unpack('>H', data[offset:offset+2])[0]
    offset += 2 + interfaces_count * 2
    
    # Fields
    fields_count = struct.unpack('>H', data[offset:offset+2])[0]
    offset += 2
    for _ in range(fields_count):
        offset += 6 # access_flags, name_index, descriptor_index
        attributes_count = struct.unpack('>H', data[offset:offset+2])[0]
        offset += 2
        for _ in range(attributes_count):
            offset += 2 # attribute_name_index
            attr_len = struct.unpack('>I', data[offset:offset+4])[0]
            offset += 4 + attr_len
            
    # Methods
    methods_count = struct.unpack('>H', data[offset:offset+2])[0]
    offset += 2
    print(f"Methods count: {methods_count}")
    for _ in range(methods_count):
        access_flags, name_idx, desc_idx = struct.unpack('>HHH', data[offset:offset+6])
        offset += 6
        
        name = cp[name_idx]
        desc = cp[desc_idx]
        print(f"  - {name} {desc}")
        
        attributes_count = struct.unpack('>H', data[offset:offset+2])[0]
        offset += 2
        for _ in range(attributes_count):
            offset += 2 # attribute_name_index
            attr_len = struct.unpack('>I', data[offset:offset+4])[0]
            offset += 4 + attr_len

if __name__ == '__main__':
    file_path = r'.\app\build\intermediates\built_in_kotlinc\prereleaseDebug\compilePrereleaseDebugKotlin\classes\com\lagradost\cloudstream3\MovieSearchResponse.class'
    parse_class_file(file_path)
