import xml.etree.ElementTree as ET
import os
import sys

def parse_node(node, depth=0):
    text = node.attrib.get('text', '')
    content_desc = node.attrib.get('content-desc', '')
    resource_id = node.attrib.get('resource-id', '')
    bounds = node.attrib.get('bounds', '')
    
    if text or content_desc or resource_id:
        indent = "  " * depth
        try:
            # print cleanly using ascii fallback if needed
            text_clean = text.encode('ascii', errors='replace').decode('ascii')
            desc_clean = content_desc.encode('ascii', errors='replace').decode('ascii')
            print(f"{indent}ID: {resource_id} | Text: '{text_clean}' | Desc: '{desc_clean}' | Bounds: {bounds}")
        except Exception:
            pass
        
    for child in node:
        parse_node(child, depth + 1)

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass
        
    path = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\window_dump.xml"
    if not os.path.exists(path):
        print("dump file not found")
        return
        
    try:
        tree = ET.parse(path)
        root = tree.getroot()
        parse_node(root)
    except Exception as e:
        print(f"Error parsing xml: {e}")

if __name__ == "__main__":
    main()
