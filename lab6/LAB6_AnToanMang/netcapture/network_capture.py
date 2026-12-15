from os import getenv

from scapy.all import IP, TCP, conf, sniff

PORT = int(getenv("LAB6_PORT", "8080"))


def find_loopback():
    for card in conf.ifaces.values():
        if "npf_loopback" in card.network_name.lower():
            return card
        if card.name == "lo":
            return card
    return None


def show_packet(pkt):
    if IP in pkt and TCP in pkt:
        src = f"{pkt[IP].src}:{pkt[TCP].sport}"
        dst = f"{pkt[IP].dst}:{pkt[TCP].dport}"
        print(f"{src:>21} -> {dst:<21} Flags={pkt[TCP].flags} Len={len(pkt)}")


loopback = find_loopback()
if loopback is None:
    print("[LOI] Khong thay Loopback. Kiem tra Npcap.")
    raise SystemExit(1)

print("Card:", loopback.name)
print(f"Listening for local TCP {PORT} (30 seconds)...", flush=True)
sniff(iface=loopback, filter=f"tcp port {PORT}", prn=show_packet,
      count=20, timeout=30, store=False)
print("Capture finished.")
