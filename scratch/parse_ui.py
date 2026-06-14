import sys
import io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
import xml.etree.ElementTree as ET

def parse_xml():
    xml_path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\53d02d80-a923-402a-8688-0058f636288d\view.xml"
    tree = ET.parse(xml_path)
    root = tree.getroot()
    
    clickable_elements = []
    
    def traverse(node):
        clickable = node.attrib.get('clickable') == 'true'
        text = node.attrib.get('text', '')
        res_id = node.attrib.get('resource-id', '')
        bounds = node.attrib.get('bounds', '')
        content_desc = node.attrib.get('content-desc', '')
        cls = node.attrib.get('class', '')
        
        if clickable or text or res_id:
            clickable_elements.append({
                'class': cls,
                'id': res_id,
                'text': text,
                'desc': content_desc,
                'clickable': clickable,
                'bounds': bounds
            })
            
        for child in node:
            traverse(child)
            
    traverse(root)
    
    print(f"Total elements: {len(clickable_elements)}")
    for idx, el in enumerate(clickable_elements):
        # Print if text matches common keywords or is clickable
        if el['clickable'] or 'search' in el['id'].lower() or 'tab' in el['id'].lower() or el['text']:
            print(f"{idx}: Class={el['class']} ID={el['id']} Text='{el['text']}' Desc='{el['desc']}' Clickable={el['clickable']} Bounds={el['bounds']}")

if __name__ == "__main__":
    parse_xml()
