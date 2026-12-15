from http.server import BaseHTTPRequestHandler, HTTPServer
from os import getenv
from pathlib import Path

PORT = int(getenv("LAB6_PORT", "8080"))
BASE = Path(__file__).resolve().parent
PAGES = {"/": "index.html", "/admin": "admin.html"}


class LabHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        name = PAGES.get(self.path)
        if name is None:
            body = "Page not found".encode("utf-8")
            self.send_response(404)
            self.send_header("Content-Type", "text/plain; charset=utf-8")
        else:
            body = (BASE / name).read_bytes()
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")

        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


if __name__ == "__main__":
    with HTTPServer(("127.0.0.1", PORT), LabHandler) as server:
        print(f"HTML server: http://127.0.0.1:{PORT}", flush=True)
        print("Pages:", ", ".join(PAGES), flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            print("Server stopped.")
