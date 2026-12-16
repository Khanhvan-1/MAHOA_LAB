import threading
import tkinter as tk

from scapy.all import ARP, Ether, conf, srp


def ask_gateway():
    output.delete("1.0", tk.END)
    output.insert(tk.END, "Dang gui ARP toi gateway...\n")
    threading.Thread(target=worker, daemon=True).start()


def worker():
    iface, my_ip, gateway = conf.route.route("0.0.0.0")
    card = conf.ifaces.dev_from_networkname(iface)
    packet = Ether(dst="ff:ff:ff:ff:ff:ff") / ARP(pdst=gateway)
    answered, _ = srp(packet, iface=iface, timeout=3, retry=1, verbose=False)
    lines = [f"Card    : {card.name}", f"IP may  : {my_ip}", f"Gateway : {gateway}"]
    if answered:
        for _, reply in answered:
            lines.append(f"MAC     : {reply.hwsrc}")
    else:
        lines.append("No ARP reply.")
    window.after(0, show, lines)


def show(lines):
    output.delete("1.0", tk.END)
    output.insert(tk.END, "\n".join(lines) + "\n")


window = tk.Tk()
window.title("Lab 6 - Gateway IP/MAC")
tk.Label(window, text="Chi dung tren mang rieng cua minh").pack(pady=(8, 0))
tk.Button(window, text="Hoi ARP gateway", width=18, command=ask_gateway).pack(pady=8)
output = tk.Text(window, width=46, height=6)
output.pack(padx=10, pady=8)
window.mainloop()
