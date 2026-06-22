import subprocess
import os

def take_screenshot():
    artifact_dir = r"C:\Users\Anurag\.gemini\antigravity\brain\56419562-77aa-4e05-92ae-64aa7d295ef4"
    out_path = os.path.join(artifact_dir, "current_emulator_screen.png")
    
    # Run adb exec-out screencap -p
    print("Capturing screen from emulator...")
    try:
        with open(out_path, "wb") as f:
            subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=f, check=True)
        print(f"Screenshot saved to {out_path}")
    except Exception as e:
        print("Failed to capture screenshot:", e)

if __name__ == "__main__":
    take_screenshot()
