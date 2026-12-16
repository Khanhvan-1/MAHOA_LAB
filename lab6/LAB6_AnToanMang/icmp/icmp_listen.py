from pathlib import Path

from scapy.all import ICMP, IP, conf, sniff, wrpcap

OUTPUT = Path(__file__).resolve().parent / "icmp_original.pcap"


def find_loopback():
    for card in conf.ifaces.values():
        if "npf_loopback" in card.network_name.lower():
            return card
        if card.name == "lo":
            return card
    return None


def show_icmp(pkt):
    if IP in pkt and ICMP in pkt:
        icmp = pkt[ICMP]
        print(f"{pkt[IP].src} -> {pkt[IP].dst} Type={icmp.type} "
              f"ID={icmp.id} Seq={icmp.seq} Payload={len(icmp.payload)} bytes")


loopback = find_loopback()
if loopback is None:
    print("[LOI] Khong thay Loopback. Kiem tra Npcap.")
    raise SystemExit(1)

OUTPUT.unlink(missing_ok=True)
print("Waiting for local ping (30 seconds)...", flush=True)
packets = sniff(iface=loopback, filter="icmp", prn=show_icmp,
                count=6, timeout=30)

requests = [p for p in packets if ICMP in p and p[ICMP].type == 8]
if not requests:
    print("No echo request captured.")
    raise SystemExit(1)

wrpcap(str(OUTPUT), requests[0])
print("Saved:", OUTPUT.name)
