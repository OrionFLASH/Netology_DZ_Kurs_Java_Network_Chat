from django.apps import AppConfig


class NetworkChatTaskConfig(AppConfig):
    """Конфигурация приложения с задачей по чату."""

    default_auto_field = "django.db.models.BigAutoField"
    name = "tasks.network_chat_task"
