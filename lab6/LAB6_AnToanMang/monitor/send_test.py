import asyncio
from getpass import getpass

from telegram import Bot
from telegram.error import TelegramError


async def main():
    token = getpass("Bot token (hidden): ").strip()
    chat_text = input("Chat ID: ").strip()
    try:
        chat_id = int(chat_text)
    except ValueError:
        print("Chat ID phai la so.")
        return

    async with Bot(token) as bot:
        text = "Lab 6 | Tin nhan thu nghiem"
        await bot.send_message(chat_id=chat_id, text=text)
        print("Sent:", text)


try:
    asyncio.run(main())
except TelegramError as error:
    print("[LOI]", type(error).__name__)
