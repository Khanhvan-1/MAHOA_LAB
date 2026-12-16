import socket
import tkinter as tk
from os import getenv

PORT = int(getenv("LAB6_PORT", "8080"))
HOST = "127.0.0.1"


def check(port):
    try:
        with socket.create_connection((HOST, port), timeout=3):
            return "OPEN"
    except ConnectionRefusedError:
        return "CLOSED (refused)"
    except OSError as error:
        return f"UNKNOWN ({type(error).__name__})"


def scan():
    output.delete("1.0", tk.END)
    for port in [80, 443, PORT]:
        output.insert(tk.END, f"{HOST}:{port}  {check(port)}\n")
        window.update()


window = tk.Tk()
window.title("Lab 6 - Port Scanner")
tk.Button(window, text="Quet", width=12, command=scan).pack(pady=8)
output = tk.Text(window, width=45, height=6)
output.pack(padx=10, pady=8)
window.mainloop()
