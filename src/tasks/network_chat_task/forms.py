"""Формы приложения network_chat_task."""

from django import forms

from tasks.network_chat_task.models import ChatMessage


class ChatMessageForm(forms.ModelForm):
    """Форма создания сообщения чата.

    Валидация сосредоточена в форме, чтобы шаблон оставался максимально простым.
    """

    class Meta:
        """Настройки связывания полей модели и элементов формы."""

        model = ChatMessage
        fields = ("author", "text")
        widgets = {
            "author": forms.TextInput(
                attrs={"class": "chat-form__input", "placeholder": "Введите имя"}
            ),
            "text": forms.Textarea(
                attrs={
                    "class": "chat-form__textarea",
                    "placeholder": "Введите сообщение",
                    "rows": 4,
                }
            ),
        }
