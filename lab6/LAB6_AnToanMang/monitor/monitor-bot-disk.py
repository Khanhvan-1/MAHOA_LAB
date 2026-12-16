import asyncio
from getpass import getpass
from pathlib import Path

import psutil
from telegram import Bot
from telegram.error import TelegramError

SAMPLES = 3
WAIT = 60


async def main():
    token = getpass("Bot token (hidden): ").strip()
    chat_text = input("Chat ID: ").strip()
    try:
        chat_id = int(chat_text)
    except ValueError:
        print("Chat ID phai la so.")
        return

    async with Bot(token) as bot:
        for n in range(1, SAMPLES + 1):
            cpu = psutil.cpu_percent(interval=1)
            ram = psutil.virtual_memory().percent
            disk = psutil.disk_usage(Path.cwd().anchor).percent
            text = f"Lab 6 | Sample {n}\nCPU: {cpu}%\nRAM: {ram}%\nDisk: {disk}%"
            await bot.send_message(chat_id=chat_id, text=text)
            print(f"Sent: Sample {n} | CPU {cpu}% | RAM {ram}% | Disk {disk}%", flush=True)
            if n < SAMPLES:
                await asyncio.sleep(WAIT)


try:
    asyncio.run(main())
except TelegramError as error:
    print("[LOI]", type(error).__name__)
