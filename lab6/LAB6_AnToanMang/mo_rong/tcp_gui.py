import queue
import threading
import tkinter as tk
from os import getenv

from scapy.all import IP, TCP, conf, sniff

PORT = int(getenv("LAB6_PORT", "8080"))
lines = queue.Queue()


def find_loopback():
    for card in conf.ifaces.values():
        if "npf_loopback" in card.network_name.lower() or card.name == "lo":
            return card
    return None


def show_packet(pkt):
    if IP in pkt and TCP in pkt:
        src = f"{pkt[IP].src}:{pkt[TCP].sport}"
        dst = f"{pkt[IP].dst}:{pkt[TCP].dport}"
        lines.put(f"{src:>21} -> {dst:<21} {str(pkt[TCP].flags):<3}")


def capture():
    sniff(iface=find_loopback(), filter=f"tcp port {PORT}", prn=show_packet,
          count=12, timeout=30, store=False)
    lines.put("Capture finished.")


def start():
    output.delete("1.0", tk.END)
    output.insert(tk.END, f"Listening for local TCP {PORT} (30 seconds)...\n")
    threading.Thread(target=capture, daemon=True).start()


def poll():
    while not lines.empty():
        output.insert(tk.END, lines.get() + "\n")
        output.see(tk.END)
    window.after(200, poll)


window = tk.Tk()
window.title("Lab 6 - TCP Loopback")
tk.Button(window, text="Bat goi 30 giay", width=18, command=start).pack(pady=8)
output = tk.Text(window, width=62, height=15, font=("Consolas", 10))
output.pack(padx=10, pady=8)
window.after(200, poll)
window.mainloop()
