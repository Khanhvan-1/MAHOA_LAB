from pathlib import Path

from scapy.all import ICMP, IP, Raw, rdpcap, wrpcap

BASE = Path(__file__).resolve().parent
ORIGINAL = BASE / "icmp_original.pcap"
MODIFIED = BASE / "icmp_modified.pcap"
NEW_PAYLOAD = b"LAB6_MODIFIED"

if ORIGINAL.exists():
    packet = rdpcap(str(ORIGINAL))[0]
    print("Source: captured ping (icmp_original.pcap)")
else:
    packet = IP(dst="127.0.0.1") / ICMP(id=1, seq=1) / Raw(b"LAB6")
    print("Source: offline practice packet (in memory)")

if IP not in packet or ICMP not in packet:
    print("[LOI] Goi khong co IP/ICMP.")
    raise SystemExit(1)

original = packet[IP]
old_payload = bytes(original[ICMP].payload)
print("Old payload:", len(old_payload), "bytes", old_payload[:16])

modified = original.copy()
modified[ICMP].remove_payload()
modified[ICMP].add_payload(Raw(NEW_PAYLOAD))

del modified[IP].len
del modified[IP].chksum
del modified[ICMP].chksum
modified = IP(bytes(modified))

print("New payload:", len(NEW_PAYLOAD), "bytes", NEW_PAYLOAD)
print("IP len:", modified[IP].len)
modified.show()

wrpcap(str(MODIFIED), modified)
check = rdpcap(str(MODIFIED))[0]
print("Saved:", MODIFIED.name, "| Read back:", check.summary())
