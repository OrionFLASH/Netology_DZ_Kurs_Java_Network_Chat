from django.db import models


class ChatMessage(models.Model):
    """Модель сообщения учебного чата.

    Сущность хранит автора и текст сообщения.
    Время создания нужно для корректной сортировки и отображения истории.
    """

    author = models.CharField("Автор", max_length=100)
    text = models.TextField("Сообщение", max_length=2000)
    created_at = models.DateTimeField("Создано", auto_now_add=True)

    class Meta:
        """Метаданные модели для административной панели и ORM."""

        ordering = ("-created_at",)
        verbose_name = "Сообщение чата"
        verbose_name_plural = "Сообщения чата"

    def __str__(self) -> str:
        """Возвращает строку для отображения объекта в админке и shell."""
        short_text: str = self.text[:40]
        suffix: str = "..." if len(self.text) > 40 else ""
        return f"{self.author}: {short_text}{suffix}"
