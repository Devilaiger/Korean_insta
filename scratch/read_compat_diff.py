import sys

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except AttributeError:
        pass

    filepath = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch\compat_diff.txt"
    try:
        with open(filepath, 'r', encoding='utf-16') as f:
            content = f.read()
        print(content)
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    main()
