import os
import sqlite3

conversations_dir = r"C:\Users\Anurag\.gemini\antigravity-ide\conversations"
query = "mplayer"

db_files = [
    "fa6363a8-98f1-4eb4-b2cb-5579b40df1a0.db",
    "c24f7d94-8b51-4a5b-a435-5fd8f3400cdd.db",
    "c777878d-3335-480f-9ab2-9c4812ec5ca2.db",
    "e94f01df-a2eb-4ae5-a66b-01514a29569a.db",
    "ea85c463-9d55-440f-8955-90bab1d80908.db"
]

for file in db_files:
    file_path = os.path.join(conversations_dir, file)
    if not os.path.exists(file_path):
        continue
    
    conn = sqlite3.connect(file_path)
    cursor = conn.cursor()
    cursor.execute("SELECT name FROM sqlite_master WHERE type='table';")
    tables = [row[0] for row in cursor.fetchall()]
    
    for table in tables:
        try:
            cursor.execute(f"SELECT * FROM {table}")
            rows = cursor.fetchall()
            columns = [col[0] for col in cursor.description]
            for r_idx, row in enumerate(rows):
                row_dict = dict(zip(columns, row))
                row_str = str(row_dict).lower()
                if query in row_str:
                    print("=" * 80)
                    print(f"MATCH IN FILE: {file} | TABLE: {table} | ROW: {r_idx}")
                    print("=" * 80)
                    # Let's inspect other columns
                    for col in columns:
                        val = row_dict[col]
                        if val:
                            val_str = str(val)
                            if len(val_str) > 1000:
                                # Look for query and print around it
                                idx = val_str.lower().find(query)
                                start = max(0, idx - 400)
                                end = min(len(val_str), idx + 600)
                                print(f"--- {col} (Snippet around '{query}'):\n{val_str[start:end]}\n---")
                            else:
                                print(f"--- {col}:\n{val_str}\n---")
                    print("-" * 80)
        except Exception as e:
            pass
    conn.close()
