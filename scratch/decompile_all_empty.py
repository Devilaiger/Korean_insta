import os
import subprocess

jadx_jar = r"c:\Users\Anurag\Downloads\jadx-gui-1.5.5-with-jre-win\lib\jadx-gui-1.5.5-all.jar"
plugins_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins"
output_base = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\9616a2c4-0052-4ace-b408-f18b88c1510b\scratch\decompiled"

empty_extensions = [
    "FullMatchShows",
    "KatMovieHDProvider",
    "Pelisplushd",
    "ShowFlixProvider",
    "Subsplease",
    "WebCric"
]

for ext in empty_extensions:
    cs3_path = os.path.join(plugins_dir, f"{ext}.cs3")
    if os.path.exists(cs3_path):
        print(f"Found working binary: {cs3_path}")
        out_dir = os.path.join(output_base, ext)
        cmd = ["java", "-cp", jadx_jar, "jadx.cli.JadxCLI", "-d", out_dir, cs3_path]
        print(f"Decompiling {ext}...")
        subprocess.run(cmd, check=False)
    else:
        print(f"No working binary found for {ext} in assets/plugins")
