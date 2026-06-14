import os

def main():
    filepath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\compat_diff.txt"
    if not os.path.exists(filepath):
        print("Diff file not found")
        return
        
    with open(filepath, 'r', encoding='utf-16') as f:
        lines = f.readlines()
        
    print(f"Printing first 100 lines of {filepath}:")
    for i in range(min(100, len(lines))):
        print(f"{i+1}: {lines[i].strip()}")

if __name__ == "__main__":
    main()
