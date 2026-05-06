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

    def test_post_invalid_data_does_not_create_message(self) -> None:
        """POST-запрос с пустыми полями не создаёт запись и возвращает страницу."""
        response = self.client.post(
            reverse("network_chat_task:chat_page"),
            data={"author": "", "text": ""},
        )
        self.assertEqual(response.status_code, 200)
        self.assertEqual(ChatMessage.objects.count(), 0)
        self.assertIn("author", response.context["form"].errors)
        self.assertIn("text", response.context["form"].errors)

    def test_messages_are_sorted_newest_first(self) -> None:
        """Сообщения на странице отсортированы в порядке убывания даты создания."""
        old_message: ChatMessage = ChatMessage.objects.create(
            author="First", text="Первое сообщение"
        )
        new_message: ChatMessage = ChatMessage.objects.create(
            author="Second", text="Второе сообщение"
        )
        response = self.client.get(reverse("network_chat_task:chat_page"))
        self.assertEqual(response.status_code, 200)
        messages = list(response.context["messages"])
        self.assertEqual(messages[0].id, new_message.id)
        self.assertEqual(messages[1].id, old_message.id)

    def test_message_text_escaped_in_template(self) -> None:
        """HTML-теги в тексте сообщения экранируются в шаблоне."""
        ChatMessage.objects.create(author="Safe", text="<script>alert(1)</script>")
        response = self.client.get(reverse("network_chat_task:chat_page"))
        self.assertContains(response, "&lt;script&gt;alert(1)&lt;/script&gt;")
