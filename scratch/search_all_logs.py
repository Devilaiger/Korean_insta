import os

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                content = f.read()
            
            lines = content.splitlines()
            matches = [line for line in lines if "castle" in line.lower()]
            if matches:
                print(f"File {filename}: Found {len(matches)} matches for 'castle'")
                for m in matches[:5]:
                    print(f"  {m.strip()}")
        except Exception as e:
            print(f"Error reading {filename}: {e}")

if __name__ == "__main__":
    main()
