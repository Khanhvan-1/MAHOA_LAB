import asyncio
from getpass import getpass

from telegram import Bot
from telegram.error import InvalidToken, NetworkError, TelegramError


async def main():
    token = getpass("Bot token (hidden): ").strip()
    async with Bot(token) as bot:
        me = await bot.get_me()
        print("Bot username: @" + me.username)
        updates = await bot.get_updates(timeout=10)
        found = {}
        for update in updates:
            msg = update.effective_message
            if msg is None or not msg.text:
                continue
            command = msg.text.split()[0].split("@")[0]
            if command in ("/start", "/id"):
                found[msg.chat.id] = msg.chat.type

        if not found:
            print("Chua thay /start. Gui /start cho bot roi chay lai.")
        for chat_id, chat_type in found.items():
            print("Type:", chat_type, "| Chat ID:", chat_id)


try:
    asyncio.run(main())
except InvalidToken:
    print("[LOI] Token sai.")
except NetworkError as error:
    print("[LOI]", type(error).__name__)
except TelegramError as error:
    print("[LOI]", type(error).__name__)
