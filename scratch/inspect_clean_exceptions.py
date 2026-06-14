import os
import re

def main():
    scratch_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\scratch"
    files = [f for f in os.listdir(scratch_dir) if f.endswith(".txt")]
    
    unique_exceptions = {}
    
    for filename in files:
        filepath = os.path.join(scratch_dir, filename)
        try:
            with open(filepath, 'r', encoding='utf-8', errors='ignore') as f:
                lines = f.readlines()
        except Exception:
            continue
            
        i = 0
        while i < len(lines):
            line = lines[i]
            # Check for crash start
            if "Exception" in line or "NoSuchMethodError" in line or "No virtual method" in line or "ClassCastException" in line:
                # Get the exception header
                header = line.strip()
                # Read next few lines to get the provider context
                trace = []
                k = i + 1
                while k < min(len(lines), i + 25):
                    next_line = lines[k].strip()
                    if next_line.startswith("at ") or "System.err" in lines[k] or "W/" in lines[k]:
                        trace.append(next_line)
                    else:
                        break
                    k += 1
                
                # Check if this trace is related to providers or our compatibility layer
                is_relevant = False
                for t in trace:
                    if "com.cncverse" in t or "com.lagradost" in t or "com.seoulentertainment" in t or "Provider" in t:
                        is_relevant = True
                        break
                
                if is_relevant:
                    key = (header, tuple(trace[:5]))
                    if key not in unique_exceptions:
                        unique_exceptions[key] = (filename, i + 1)
                
                i = k - 1
            i += 1
            
    print(f"Found {len(unique_exceptions)} unique provider exceptions:")
    for (header, trace), (filename, line_num) in unique_exceptions.items():
        print(f"\n[{filename}:{line_num}] {header}")
        for t in trace:
            print(f"  {t}")

if __name__ == "__main__":
    main()
