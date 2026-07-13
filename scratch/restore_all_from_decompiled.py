import os
import shutil

decompiled_base = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\9616a2c4-0052-4ace-b408-f18b88c1510b\scratch\decompiled"
workspace_base = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"

# 1. Map each empty/corrupted extension to its relative module path and package subpath
restorations = [
    {
        "name": "FullMatchShows",
        "mod_path": "FullMatchShows",
        "pkg_path": r"com\kraptor",
        "mode": "all"
    },
    {
        "name": "WebCric",
        "mod_path": "WebCric",
        "pkg_path": r"com\byayzen",
        "mode": "all"
    }
]

# Helper to check if Subsplease folder exists directly or nested
subsplease_direct = os.path.join(workspace_base, "Subsplease")
if os.path.exists(subsplease_direct):
    for r in restorations:
        if r["name"] == "Subsplease":
            r["mod_path"] = "Subsplease"

for r in restorations:
    name = r["name"]
    src_dir = os.path.join(decompiled_base, name, "sources", r["pkg_path"])
    
    if not os.path.exists(src_dir):
        print(f"Skipping {name}: Decompiled source folder not found at {src_dir}")
        continue
        
    dest_dir = os.path.join(workspace_base, r["mod_path"], "src", "main", "java", r["pkg_path"])
    
    if r["mode"] == "replace":
        # Delete kotlin folder to avoid conflicts
        kotlin_src_dir = os.path.join(workspace_base, r["mod_path"], "src", "main", "kotlin", r["pkg_path"])
        if os.path.exists(kotlin_src_dir):
            print(f"[{name}] Deleting old Kotlin sources at {kotlin_src_dir}")
            shutil.rmtree(kotlin_src_dir)
            
        if os.path.exists(dest_dir):
            shutil.rmtree(dest_dir)
            
    os.makedirs(dest_dir, exist_ok=True)
    
    print(f"[{name}] Copying decompiled files from {src_dir} to {dest_dir}...")
    files_copied = 0
    for root, dirs, files in os.walk(src_dir):
        for f in files:
            if not f.endswith(".java"):
                continue
            if r["mode"] == "complement" and f in r.get("exclude", []):
                # Skip duplicate files
                continue
                
            # Handle nested directories if any
            rel_path = os.path.relpath(root, src_dir)
            target_dir = os.path.abspath(os.path.join(dest_dir, rel_path))
            os.makedirs(target_dir, exist_ok=True)
            
            shutil.copy2(os.path.join(root, f), os.path.join(target_dir, f))
            files_copied += 1
            
    print(f"[{name}] Successfully copied {files_copied} files.")

# Rename CineStream build file back if disabled
cinestream_disabled_build = os.path.join(workspace_base, "CineStream", "build.gradle.kts.disabled")
cinestream_build = os.path.join(workspace_base, "CineStream", "build.gradle.kts")
if os.path.exists(cinestream_disabled_build):
    os.rename(cinestream_disabled_build, cinestream_build)
    print("Renamed CineStream build.gradle.kts back to active status.")
