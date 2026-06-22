import sys
import os
import re
import subprocess
import xml.etree.ElementTree as ET

try:
    sys.stdout.reconfigure(encoding='utf-8')
except AttributeError:
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

def dump_ui():
    xml_path = "window_dump.xml"
    print("Dumping UI hierarchy from emulator...")
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/window_dump.xml"], check=True)
    subprocess.run(["adb", "pull", "/sdcard/window_dump.xml", xml_path], check=True)
    return xml_path

def take_screenshot(name="after_action.png"):
    artifact_dir = r"C:\Users\Anurag\.gemini\antigravity\brain\56419562-77aa-4e05-92ae-64aa7d295ef4"
    out_path = os.path.join(artifact_dir, name)
    print(f"Capturing screenshot to {out_path}...")
    with open(out_path, "wb") as f:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=f, check=True)
    print("Screenshot saved.")

def parse_bounds(bounds_str):
    m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds_str)
    if m:
        x1, y1, x2, y2 = map(int, m.groups())
        return (x1 + x2) // 2, (y1 + y2) // 2
    return None

def main():
    if len(sys.argv) < 2:
        print("Usage: python click_element.py <search_query> [index_to_click]")
        # Just dump and print all interactive elements
        xml_path = dump_ui()
        tree = ET.parse(xml_path)
        root = tree.getroot()
        elements = []
        def traverse(node):
            text = node.attrib.get("text", "")
            res_id = node.attrib.get("resource-id", "")
            desc = node.attrib.get("content-desc", "")
            clickable = node.attrib.get("clickable") == "true"
            bounds = node.attrib.get("bounds", "")
            if clickable or text or res_id or desc:
                elements.append((node.attrib.get("class", ""), res_id, text, desc, clickable, bounds))
            for child in node:
                traverse(child)
        traverse(root)
        print(f"\nAll interactive elements:")
        for idx, el in enumerate(elements):
            print(f"{idx}: Class={el[0]} ID={el[1]} Text='{el[2]}' Desc='{el[3]}' Clickable={el[4]} Bounds={el[5]}")
        return

    query = sys.argv[1].lower()
    click_idx = int(sys.argv[2]) if len(sys.argv) > 2 else None

    xml_path = dump_ui()
    tree = ET.parse(xml_path)
    root = tree.getroot()
    
    matches = []
    
    def traverse(node):
        text = node.attrib.get("text", "")
        res_id = node.attrib.get("resource-id", "")
        desc = node.attrib.get("content-desc", "")
        bounds = node.attrib.get("bounds", "")
        clickable = node.attrib.get("clickable") == "true"
        
        # Check if matches query
        if query in text.lower() or query in res_id.lower() or query in desc.lower() or query in node.attrib.get("class", "").lower():
            matches.append({
                "class": node.attrib.get("class", ""),
                "id": res_id,
                "text": text,
                "desc": desc,
                "clickable": clickable,
                "bounds": bounds
            })
            
        for child in node:
            traverse(child)
            
    traverse(root)
    
    if not matches:
        print(f"No matches found for query: '{query}'")
        return
        
    print(f"Found {len(matches)} matches for '{query}':")
    for idx, match in enumerate(matches):
        print(f"{idx}: Text='{match['text']}' ID='{match['id']}' Desc='{match['desc']}' Bounds={match['bounds']} Clickable={match['clickable']}")
        
    if click_idx is not None:
        if click_idx < 0 or click_idx >= len(matches):
            print("Invalid index to click.")
            return
        target = matches[click_idx]
        center = parse_bounds(target["bounds"])
        if center:
            cx, cy = center
            print(f"Clicking on match {click_idx} at center ({cx}, {cy})...")
            subprocess.run(["adb", "shell", "input", "tap", str(cx), str(cy)], check=True)
            # Wait a bit for transition
            import time
            time.sleep(2)
            take_screenshot(f"screen_after_click_{query}_{click_idx}.png")
        else:
            print("Could not parse bounds for target element.")
    else:
        print("\nTo click one of these, run: python click_element.py <query> <index>")

if __name__ == "__main__":
    main()
