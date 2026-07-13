import os
import subprocess
import sys

jadx_jar = r"c:\Users\Anurag\Downloads\jadx-gui-1.5.5-with-jre-win\lib\jadx-gui-1.5.5-all.jar"
plugins_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\app\src\main\assets\plugins"
output_base = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\9616a2c4-0052-4ace-b408-f18b88c1510b\scratch\decompiled"

def decompile(plugin_name):
    cs3_path = os.path.join(plugins_dir, f"{plugin_name}.cs3")
    if not os.path.exists(cs3_path):
        print(f"Plugin file not found: {cs3_path}")
        return False
        
    out_dir = os.path.join(output_base, plugin_name)
    os.makedirs(out_dir, exist_ok=True)
    
    cmd = [
        "java", "-cp", jadx_jar, "jadx.cli.JadxCLI",
        "-d", out_dir,
        cs3_path
    ]
    
    print(f"Decompiling {plugin_name} to {out_dir}...")
    try:
        res = subprocess.run(cmd, capture_output=True, text=True, check=True)
        print("Decompilation completed successfully!")
        return True
    except subprocess.CalledProcessError as e:
        print(f"Jadx failed with exit code {e.returncode}")
        print("Stdout:", e.stdout)
        print("Stderr:", e.stderr)
        return False

if __name__ == "__main__":
    name = sys.argv[1] if len(sys.argv) > 1 else "CinemaCity"
    decompile(name)
