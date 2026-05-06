"""Маршрутизация приложения network_chat_task."""

from django.urls import path

from tasks.network_chat_task.views import chat_page

app_name = "network_chat_task"

urlpatterns = [
    path("", chat_page, name="chat_page"),
]
