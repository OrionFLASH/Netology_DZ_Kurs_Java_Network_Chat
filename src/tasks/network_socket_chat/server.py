"""TCP-сервер учебного сетевого чата.

Сервер принимает подключения клиентов, получает сообщения и рассылает их всем
участникам. Все события фиксируются в `file.log`.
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
logger = get_file_logger("network_socket_chat.server")


def load_socket_config() -> dict[str, Any]:
    """Загружает настройки сетевого чата из `config.json`."""
    with CONFIG_PATH.open("r", encoding="utf-8") as config_file:
        config_data: dict[str, Any] = json.load(config_file)
    return dict(config_data["network_chat"])


class ChatServer:
    """Класс TCP-сервера чата с широковещательной рассылкой сообщений."""

    def __init__(self, host: str, port: int) -> None:
        self.host: str = host
        self.port: int = port
        self.server_socket: socket.socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        self.clients: list[socket.socket] = []
        self.lock = threading.Lock()

    def start(self) -> None:
        """Запускает сервер и начинает приём входящих подключений."""
        self.server_socket.bind((self.host, self.port))
        self.server_socket.listen()
        logger.info("Сервер запущен на %s:%s", self.host, self.port)
        print(f"Сервер запущен на {self.host}:{self.port}")

        while True:
            client_socket, client_address = self.server_socket.accept()
            with self.lock:
                self.clients.append(client_socket)
            logger.info("Подключен клиент: %s:%s", client_address[0], client_address[1])
            threading.Thread(
                target=self._handle_client, args=(client_socket, client_address), daemon=True
            ).start()

    def _handle_client(self, client_socket: socket.socket, client_address: tuple[str, int]) -> None:
        """Обрабатывает чтение сообщений от одного клиента."""
        try:
            while True:
                data: bytes = client_socket.recv(4096)
                if not data:
                    break
                message: str = data.decode("utf-8").strip()
                if not message:
                    continue
                logger.info("Получено сообщение от %s:%s -> %s", client_address[0], client_address[1], message)
                self._broadcast(message, sender_socket=client_socket)
        except ConnectionError:
            logger.info("Разрыв соединения с клиентом: %s:%s", client_address[0], client_address[1])
        finally:
            self._disconnect_client(client_socket, client_address)

    def _broadcast(self, message: str, sender_socket: socket.socket) -> None:
        """Рассылает сообщение всем клиентам, кроме отправителя."""
        encoded_message: bytes = message.encode("utf-8")
        with self.lock:
            clients_snapshot: list[socket.socket] = list(self.clients)

        for client in clients_snapshot:
            if client is sender_socket:
                continue
            try:
                client.sendall(encoded_message)
                logger.info("Сообщение отправлено клиенту")
            except ConnectionError:
                self._disconnect_client(client, ("unknown", 0))

    def _disconnect_client(
        self, client_socket: socket.socket, client_address: tuple[str, int]
    ) -> None:
        """Корректно отключает клиента и удаляет его из реестра."""
        with self.lock:
            if client_socket in self.clients:
                self.clients.remove(client_socket)
        try:
            client_socket.close()
        finally:
            logger.info("Клиент отключен: %s:%s", client_address[0], client_address[1])


if __name__ == "__main__":
    socket_config: dict[str, Any] = load_socket_config()
    chat_server = ChatServer(
        host=str(socket_config["host"]),
        port=int(socket_config["port"]),
    )
    chat_server.start()

