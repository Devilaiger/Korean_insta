import http.server
import socketserver
import os

PORT = 8010
DIRECTORY = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\test"

class CORSRequestHandler(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=DIRECTORY, **kwargs)
        
    def end_headers(self):
        self.send_header('Access-Control-Allow-Origin', '*')
        self.send_header('Access-Control-Allow-Methods', 'GET, OPTIONS')
        self.send_header('Access-Control-Allow-Headers', '*')
        super().end_headers()
        
    def do_OPTIONS(self):
        self.send_response(200, "ok")
        self.end_headers()

# Change working directory so it finds files properly
os.chdir(DIRECTORY)

handler = CORSRequestHandler
socketserver.TCPServer.allow_reuse_address = True
with socketserver.TCPServer(("", PORT), handler) as httpd:
    print(f"Serving CORS-enabled files from {DIRECTORY} on port {PORT}", flush=True)
    httpd.serve_forever()
