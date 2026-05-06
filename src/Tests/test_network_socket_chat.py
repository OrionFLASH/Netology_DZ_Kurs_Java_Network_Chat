"""Тесты для задания `network_socket_chat`."""

from __future__ import annotations

import unittest
from unittest.mock import MagicMock, patch

from tasks.network_socket_chat.client import ChatClient
from tasks.network_socket_chat.common import LOG_FILE_PATH, get_file_logger


class NetworkSocketChatTests(unittest.TestCase):
    """Набор проверок базовой логики клиента и логирования."""

    def test_get_file_logger_creates_file_log_handler(self) -> None:
        """Логгер должен быть настроен на запись в `file.log`."""
        logger = get_file_logger("tests.network_socket_chat")
        self.assertTrue(logger.handlers)
        handler_paths: list[str] = [getattr(handler, "baseFilename", "") for handler in logger.handlers]
        self.assertIn(str(LOG_FILE_PATH), handler_paths)

    @patch("tasks.network_socket_chat.client.socket.socket")
    def test_client_exit_command_stops_client(self, socket_mock: MagicMock) -> None:
        """Команда `exit` должна корректно завершать работу клиента."""
        fake_socket: MagicMock = MagicMock()
        socket_mock.return_value = fake_socket

        client = ChatClient(host="127.0.0.1", port=5050, username="Tester")
        client.is_running = True
        client.send_message("exit")

        self.assertFalse(client.is_running)
        fake_socket.close.assert_called_once()
        fake_socket.sendall.assert_not_called()

    @patch("tasks.network_socket_chat.client.socket.socket")
    def test_client_sends_formatted_message(self, socket_mock: MagicMock) -> None:
        """Клиент должен отправлять сообщение в формате `username: text`."""
        fake_socket: MagicMock = MagicMock()
        socket_mock.return_value = fake_socket

        client = ChatClient(host="127.0.0.1", port=5050, username="Tester")
        client.send_message("Привет")
        fake_socket.sendall.assert_called_once_with("Tester: Привет".encode("utf-8"))


if __name__ == "__main__":
    unittest.main()

