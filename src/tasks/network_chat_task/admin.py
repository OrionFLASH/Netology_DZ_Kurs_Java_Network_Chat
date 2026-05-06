from django.contrib import admin

from tasks.network_chat_task.models import ChatMessage


@admin.register(ChatMessage)
class ChatMessageAdmin(admin.ModelAdmin):
    """Настройка отображения сообщений чата в административной панели."""

    list_display = ("id", "author", "created_at")
    search_fields = ("author", "text")
    ordering = ("-created_at",)
