import requests
from scapy.all import ARP, Ether, conf, get_if_hwaddr, srp


def get_vendor(mac):
    try:
        url = "https://api.macvendors.com/" + mac
        reply = requests.get(url, timeout=5)
        if reply.status_code == 200:
            return reply.text
        return "Unknown vendor"
    except requests.RequestException:
        return "Lookup failed"


iface, my_ip, gateway = conf.route.route("0.0.0.0")
card = conf.ifaces.dev_from_networkname(iface)

print("Card     :", card.name)
print("My IP    :", my_ip)
print("My MAC   :", get_if_hwaddr(iface))
print("Gateway  :", gateway)

ok = input("Dung mang rieng cua minh? Gui ARP toi gateway (y/N): ")
if ok.strip().lower() != "y":
    print("Da huy. Khong gui goi ARP.")
    raise SystemExit(0)

packet = Ether(dst="ff:ff:ff:ff:ff:ff") / ARP(pdst=gateway)
answered, _ = srp(packet, iface=iface, timeout=3, retry=1, verbose=False)

if not answered:
    print("No ARP reply. Kiem tra mang/card/Npcap.")
    raise SystemExit(1)

for _, reply in answered:
    print("ARP reply:", reply.psrc, "is-at", reply.hwsrc)
    gw_mac = reply.hwsrc

look = input("Tra hang san xuat MAC? (y/Enter de bo qua): ")
if look.strip().lower() == "y":
    print("Vendor   :", get_vendor(gw_mac))
else:
    print("Bo qua tra hang.")
print("Go 'arp -a' de doi chieu MAC cua", gateway)
