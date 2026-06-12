import xml.etree.ElementTree as ET

tree = ET.parse("window_dump.xml")
root = tree.getroot()

for elem in root.iter():
    text = elem.attrib.get("text", "")
    res_id = elem.attrib.get("resource-id", "")
    if text:
        safe_text = text.encode("ascii", "replace").decode("ascii")
        print(f"Node: text='{safe_text}', resource-id='{res_id}', bounds='{elem.attrib.get('bounds')}'")


