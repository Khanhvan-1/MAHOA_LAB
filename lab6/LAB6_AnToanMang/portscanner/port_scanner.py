import socket
from os import getenv

PORT = int(getenv("LAB6_PORT", "8080"))
HOST = "127.0.0.1"

for port in [80, 443, PORT]:
    try:
        with socket.create_connection((HOST, port), timeout=3):
            result = "OPEN"
    except ConnectionRefusedError:
        result = "CLOSED (refused)"
    except OSError as error:
        result = f"UNKNOWN ({type(error).__name__})"
    print(f"{HOST}:{port:<6} {result}")
