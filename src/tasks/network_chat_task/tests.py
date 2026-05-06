"""Тесты приложения network_chat_task."""

from django.test import TestCase
from django.urls import reverse

from tasks.network_chat_task.models import ChatMessage


class ChatPageTests(TestCase):
    """Проверки основных сценариев страницы учебного чата."""

    def test_get_chat_page(self) -> None:
        """GET-запрос возвращает страницу и код 200."""
        response = self.client.get(reverse("network_chat_task:chat_page"))
        self.assertEqual(response.status_code, 200)

    def test_post_creates_chat_message(self) -> None:
        """POST-запрос с валидными данными создаёт сообщение в базе."""
        response = self.client.post(
            reverse("network_chat_task:chat_page"),
            data={"author": "Student", "text": "Привет, Нетология!"},
        )
        self.assertEqual(response.status_code, 302)
        self.assertEqual(ChatMessage.objects.count(), 1)
