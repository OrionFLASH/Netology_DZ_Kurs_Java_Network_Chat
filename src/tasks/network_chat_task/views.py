"""Представления приложения network_chat_task."""

import logging
from typing import Any

from django.http import HttpRequest, HttpResponse
from django.shortcuts import redirect, render

from tasks.network_chat_task.forms import ChatMessageForm
from tasks.network_chat_task.models import ChatMessage

logger = logging.getLogger(__name__)


def chat_page(request: HttpRequest) -> HttpResponse:
    """Отображает страницу чата и обрабатывает отправку новых сообщений."""
    logger.debug("Получен запрос к странице чата", extra={})
    if request.method == "POST":
        logger.info("Начата обработка отправки сообщения", extra={})
        form: ChatMessageForm = ChatMessageForm(request.POST)
        if form.is_valid():
            chat_message: ChatMessage = form.save()
            logger.info(
                "Сообщение успешно сохранено: id=%s, author=%s",
                chat_message.id,
                chat_message.author,
                extra={},
            )
            return redirect("network_chat_task:chat_page")
        logger.debug("Форма содержит ошибки валидации: %s", form.errors, extra={})
    else:
        form = ChatMessageForm()

    messages = ChatMessage.objects.all()
    logger.debug("Подготовлен список сообщений: count=%s", messages.count(), extra={})
    context: dict[str, Any] = {"form": form, "messages": messages}
    return render(request, "network_chat_task/chat_page.html", context)
