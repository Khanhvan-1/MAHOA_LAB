import time
from pathlib import Path

import psutil

for n in range(1, 4):
    cpu = psutil.cpu_percent(interval=1)
    ram = psutil.virtual_memory().percent
    text = f"Lab 6 | Sample {n} | CPU: {cpu}% | RAM: {ram}%"
    disk = psutil.disk_usage(Path.cwd().anchor).percent
    text += f" | Disk: {disk}%"
    print("Local:", text, flush=True)
    if n < 3:
        time.sleep(60)
print("Done. Khong gui tin Telegram nao.")
