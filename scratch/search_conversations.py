import os
import sqlite3

conversations_dir = r"C:\Users\Anurag\.gemini\antigravity-ide\conversations"
query = "mplayer"

for file in os.listdir(conversations_dir):
    file_path = os.path.join(conversations_dir, file)
    if not os.path.isfile(file_path):
        continue
    
    # Check if it's a sqlite db file
    if file.endswith(".db"):
        try:
            conn = sqlite3.connect(file_path)
            cursor = conn.cursor()
            # Find all tables
            cursor.execute("SELECT name FROM sqlite_master WHERE type='table';")
            tables = [row[0] for row in cursor.fetchall()]
            for table in tables:
                try:
                    cursor.execute(f"SELECT * FROM {table}")
                    rows = cursor.fetchall()
                    for r_idx, row in enumerate(rows):
                        row_str = str(row).lower()
                        if query in row_str:
                            print(f"[DB MATCH] File: {file}, Table: {table}, Row {r_idx} matches '{query}'")
                except Exception as e:
                    pass
            conn.close()
        except Exception as e:
            print(f"Error reading DB file {file}: {e}")
            
    # Check if it's a pb or other binary file by simple string searching
    else:
        try:
            with open(file_path, "rb") as f:
                content = f.read()
                if query.encode('utf-8') in content.lower():
                    print(f"[BINARY MATCH] File: {file} matches '{query}'")
        except Exception as e:
            print(f"Error reading binary file {file}: {e}")
