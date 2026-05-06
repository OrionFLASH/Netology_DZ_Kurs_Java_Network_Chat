"""Представления приложения network_chat_task."""

from typing import Any

from django.http import HttpRequest, HttpResponse
from django.shortcuts import redirect, render

from tasks.network_chat_task.forms import ChatMessageForm
from tasks.network_chat_task.models import ChatMessage


def chat_page(request: HttpRequest) -> HttpResponse:
    """Отображает страницу чата и обрабатывает отправку новых сообщений."""
    if request.method == "POST":
        form: ChatMessageForm = ChatMessageForm(request.POST)
        if form.is_valid():
            form.save()
            return redirect("network_chat_task:chat_page")
    else:
        form = ChatMessageForm()

    messages = ChatMessage.objects.all()
    context: dict[str, Any] = {"form": form, "messages": messages}
    return render(request, "network_chat_task/chat_page.html", context)
