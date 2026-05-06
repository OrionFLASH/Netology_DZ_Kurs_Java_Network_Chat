"""TCP-клиент учебного сетевого чата.

Клиент подключается к серверу, отправляет сообщения и принимает входящие.
Команда `exit` завершает работу клиента.
"""

from __future__ import annotations

import json
import socket
import threading
from pathlib import Path
from typing import Any

from tasks.network_socket_chat.common import get_file_logger

BASE_DIR: Path = Path(__file__).resolve().parents[3]
CONFIG_PATH: Path = BASE_DIR / "config.json"
logger = get_file_logger("network_socket_chat.client")


def load_socket_config() -> dict[str, Any]:
    """Загружает сетевые параметры чата из `config.json`."""
    with CONFIG_PATH.open("r", encoding="utf-8") as config_file:
        config_data: dict[str, Any] = json.load(config_file)
    return dict(config_data["network_chat"])


class ChatClient:
    """Клиент чата для консольной отправки и получения сообщений."""

    def __init__(self, host: str, port: int, username: str) -> None:
        self.host: str = host
        self.port: int = port
        self.username: str = username
        self.socket: socket.socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        self.is_running: bool = False

    def connect(self) -> None:
        """Подключается к серверу и запускает поток приёма сообщений."""
        self.socket.connect((self.host, self.port))
        self.is_running = True
        logger.info("Клиент %s подключен к %s:%s", self.username, self.host, self.port)
        print(f"Подключено к серверу {self.host}:{self.port}. Для выхода введите exit")

        threading.Thread(target=self._receive_loop, daemon=True).start()

    def _receive_loop(self) -> None:
        """Постоянно принимает сообщения от сервера."""
        try:
            while self.is_running:
                data: bytes = self.socket.recv(4096)
                if not data:
                    logger.info("Соединение с сервером закрыто")
                    break
                message: str = data.decode("utf-8").strip()
                if message:
                    logger.info("Получено сообщение: %s", message)
                    print(f"\n{message}")
        except (ConnectionError, OSError):
            logger.info("Ошибка соединения при получении сообщений")
        finally:
            self.disconnect()

    def send_message(self, text: str) -> None:
        """Отправляет сообщение на сервер или завершает клиент по команде `exit`."""
        message: str = text.strip()
        if not message:
            return
        if message.lower() == "exit":
            logger.info("Получена команда завершения от пользователя %s", self.username)
            self.disconnect()
            return

        payload: str = f"{self.username}: {message}"
        self.socket.sendall(payload.encode("utf-8"))
        logger.info("Отправлено сообщение: %s", payload)

    def disconnect(self) -> None:
        """Отключает клиента и закрывает сокет."""
        if not self.is_running:
            return
        self.is_running = False
        try:
            self.socket.shutdown(socket.SHUT_RDWR)
        except OSError:
            pass
        try:
            self.socket.close()
        finally:
            logger.info("Клиент %s отключен", self.username)
            print("Вы вышли из чата")


if __name__ == "__main__":
    socket_config: dict[str, Any] = load_socket_config()
    username: str = input("Введите имя пользователя: ").strip() or "User"
    client = ChatClient(
        host=str(socket_config["host"]),
        port=int(socket_config["port"]),
        username=username,
    )
    client.connect()
    while client.is_running:
        user_message: str = input("> ")
        client.send_message(user_message)

