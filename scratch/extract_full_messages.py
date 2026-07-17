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
    
    # We will search both tables: steps and others
    for table in tables:
        try:
            cursor.execute(f"SELECT * FROM {table}")
            rows = cursor.fetchall()
            columns = [col[0] for col in cursor.description]
            for row in rows:
                row_dict = dict(zip(columns, row))
                row_str = str(row_dict).lower()
                if query in row_str:
                    # Let's extract the human readable parts
                    content = row_dict.get('content', '') or row_dict.get('step_payload', '') or row_dict.get('value', '') or ''
                    if isinstance(content, bytes):
                        try:
                            content = content.decode('utf-8', errors='ignore')
                        except:
                            content = str(content)
                    
                    if query in content.lower():
                        print("=" * 80)
                        print(f"MATCH IN FILE: {file} | TABLE: {table}")
                        print("=" * 80)
                        # Find the lines containing the query and print them
                        lines = content.split('\n')
                        for line in lines:
                            if query in line.lower():
                                print(line.strip())
                        print("-" * 80)
        except Exception as e:
            pass
    conn.close()
