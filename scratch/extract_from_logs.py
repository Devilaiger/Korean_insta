import json
import re
import os

def find_file_contents():
    log_path = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\b50ba96e-e14e-45b6-a26c-d916e1086f37\.system_generated\logs\transcript_full.jsonl"
    if not os.path.exists(log_path):
        print("Log path does not exist.")
        return
        
    filenames = [
        "SomeTVPlugin.kt",
        "KatMovieHDPlugin.kt",
        "Helpers.kt",
        "FullMatchShows.kt",
        "FullMatchShowsPlugin.kt",
        "HgLinkExtractor.kt",
        "MixDropExtractor.kt",
        "StreamHgxtractor.kt",
        "Pelisplushd.kt",
        "PelisplushdParser.kt",
        "PelisplushdProvider.kt",
        "Extractor.kt",
        "ShowFlixParser.kt",
        "ShowFlixProvider.kt",
        "ShowFlixProviderPlugin.kt",
        "Subsplease.kt",
        "SubspleasePlugin.kt",
        "WebCric.kt",
        "WebCricPlugin.kt"
    ]
    
    found = {name: [] for name in filenames}
    
    with open(log_path, 'r', encoding='utf-8') as f:
        for line in f:
            if not any(name in line for name in filenames):
                continue
            try:
                data = json.loads(line)
            except Exception:
                continue
                
            content = data.get("content", "") or ""
            # check tool calls as well
            tool_calls = data.get("tool_calls", []) or []
            for call in tool_calls:
                args = call.get("Arguments", {})
                if isinstance(args, dict):
                    content += " " + json.dumps(args)
            
            for name in filenames:
                if name in content:
                    found[name].append(content)
                    
    for name, matches in found.items():
        print(f"File: {name} -> Found {len(matches)} occurrences")

if __name__ == "__main__":
    find_file_contents()
