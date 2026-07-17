import os
import sqlite3
import json

conversations_dir = r"C:\Users\Anurag\.gemini\antigravity-ide\conversations"
query = "mplayer"

db_files = [
    "c24f7d94-8b51-4a5b-a435-5fd8f3400cdd.db",
    "c777878d-3335-480f-9ab2-9c4812ec5ca2.db",
    "e94f01df-a2eb-4ae5-a66b-01514a29569a.db",
    "ea85c463-9d55-440f-8955-90bab1d80908.db",
    "fa6363a8-98f1-4eb4-b2cb-5579b40df1a0.db"
]

for file in db_files:
    file_path = os.path.join(conversations_dir, file)
    if not os.path.exists(file_path):
        continue
    
    print("=" * 80)
    print(f"RESULTS FOR {file}:")
    print("=" * 80)
    
    try:
        conn = sqlite3.connect(file_path)
        cursor = conn.cursor()
        
        # Check column names of 'steps' table
        cursor.execute("PRAGMA table_info(steps);")
        columns = [col[1] for col in cursor.fetchall()]
        
        # Select all rows
        cursor.execute("SELECT * FROM steps")
        rows = cursor.fetchall()
        
        for r_idx, row in enumerate(rows):
            row_dict = dict(zip(columns, row))
            # Let's inspect the fields in row_dict
            row_str = str(row_dict).lower()
            if query in row_str:
                # Print interesting keys
                # Often columns are: 'id', 'type', 'content', 'role', 'timestamp', 'step_index'
                print(f"\n--- Row {r_idx} in 'steps' ---")
                for k, v in row_dict.items():
                    if k in ['content', 'type', 'role', 'summary', 'title'] and v:
                        v_str = str(v)
                        # Truncate long content if it doesn't contain query, otherwise print matching parts
                        if len(v_str) > 500:
                            if query in v_str.lower():
                                idx = v_str.lower().find(query)
                                start = max(0, idx - 200)
                                end = min(len(v_str), idx + 300)
                                print(f"  {k} (Snippet): ... {v_str[start:end]} ...")
                            else:
                                print(f"  {k}: [Truncated {len(v_str)} chars]")
                        else:
                            print(f"  {k}: {v_str}")
                    elif query in str(v).lower():
                        v_str = str(v)
                        if len(v_str) > 500:
                            idx = v_str.lower().find(query)
                            start = max(0, idx - 200)
                            end = min(len(v_str), idx + 300)
                            print(f"  {k} (Snippet): ... {v_str[start:end]} ...")
                        else:
                            print(f"  {k}: {v_str}")
        conn.close()
    except Exception as e:
        print(f"Error reading DB file {file}: {e}")
