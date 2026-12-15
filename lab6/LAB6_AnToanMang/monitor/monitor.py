import logging
import time
from pathlib import Path

import psutil

LOG = Path(__file__).resolve().parent / "system_monitor.log"
SAMPLES = 3
WAIT = 10

logging.basicConfig(
    filename=LOG,
    filemode="w",
    level=logging.INFO,
    format="%(asctime)s %(message)s",
    encoding="utf-8",
)

disk_path = Path.cwd().anchor


def top_processes(limit=5):
    items = []
    for proc in psutil.process_iter(["pid", "name", "memory_percent"]):
        info = proc.info
        if info["memory_percent"] is not None:
            items.append(info)
    items.sort(key=lambda p: p["memory_percent"], reverse=True)
    return items[:limit]


for n in range(1, SAMPLES + 1):
    cpu = psutil.cpu_percent(interval=1)
    mem = psutil.virtual_memory().percent
    disk = psutil.disk_usage(disk_path).percent
    net = psutil.net_io_counters()
    line = (f"Sample {n} | CPU {cpu}% | Memory {mem}% | Disk {disk}% | "
            f"Network sent={net.bytes_sent} recv={net.bytes_recv}")
    print(line)
    logging.info(line)
    for p in top_processes():
        text = f"  PID={p['pid']} Name={p['name']} Mem={p['memory_percent']:.1f}%"
        print(text)
        logging.info(text)
    if n < SAMPLES:
        time.sleep(WAIT)

print("Saved:", LOG.name)
