import zipfile

def check_dex_size(path):
    print(f"\nChecking: {path}")
    try:
        with zipfile.ZipFile(path, 'r') as zip_ref:
            info = zip_ref.getinfo("classes.dex")
            print(f"  classes.dex size: {info.file_size} bytes")
    except Exception as e:
        print(f"  Error: {e}")

check_dex_size(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins\MovieBoxProvider.cs3")
check_dex_size(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins\MovieBoxProviderIN.cs3")
check_dex_size(r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins\MovieLinkBDProvider.cs3")
