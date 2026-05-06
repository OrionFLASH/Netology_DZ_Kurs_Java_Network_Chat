"""Основные настройки Django-проекта для учебных заданий."""

import json
from datetime import datetime
from pathlib import Path
from typing import Any

# Базовый путь проекта. Нужен для сборки абсолютных путей к файлам и каталогам.
BASE_DIR: Path = Path(__file__).resolve().parent.parent.parent

# Путь до пользовательского конфигурационного файла, где хранятся изменяемые параметры.
CONFIG_PATH: Path = BASE_DIR / "config.json"


def load_config() -> dict[str, Any]:
    """Загружает конфигурацию проекта из JSON-файла."""
    with CONFIG_PATH.open("r", encoding="utf-8") as config_file:
        return json.load(config_file)


CONFIG: dict[str, Any] = load_config()

# В учебном проекте допустимо хранить ключ в конфиге; для продакшена нужен безопасный секрет-хранилище.
SECRET_KEY: str = str(CONFIG["django"]["secret_key"])
DEBUG: bool = bool(CONFIG["django"]["debug"])
ALLOWED_HOSTS: list[str] = list(CONFIG["django"]["allowed_hosts"])
LOG_DIR: Path = BASE_DIR / "log"
LOG_DIR.mkdir(exist_ok=True)


def build_log_path(level: str, topic: str) -> str:
    """Формирует имя лог-файла по проектному соглашению.

    Формат имени: `Уровень_тема_ГГГГММДД_ЧЧ.log`.
    """
    timestamp: str = datetime.now().strftime("%Y%m%d_%H")
    return str(LOG_DIR / f"{level}_{topic}_{timestamp}.log")


# Application definition

INSTALLED_APPS = [
    "django.contrib.admin",
    "django.contrib.auth",
    "django.contrib.contenttypes",
    "django.contrib.sessions",
    "django.contrib.messages",
    "django.contrib.staticfiles",
    "tasks.network_chat_task",
]

MIDDLEWARE = [
    "django.middleware.security.SecurityMiddleware",
    "django.contrib.sessions.middleware.SessionMiddleware",
    "django.middleware.common.CommonMiddleware",
    "django.middleware.csrf.CsrfViewMiddleware",
    "django.contrib.auth.middleware.AuthenticationMiddleware",
    "django.contrib.messages.middleware.MessageMiddleware",
    "django.middleware.clickjacking.XFrameOptionsMiddleware",
]

ROOT_URLCONF = "core.urls"

TEMPLATES = [
    {
        "BACKEND": "django.template.backends.django.DjangoTemplates",
        "DIRS": [],
        "APP_DIRS": True,
        "OPTIONS": {
            "context_processors": [
                "django.template.context_processors.request",
                "django.contrib.auth.context_processors.auth",
                "django.contrib.messages.context_processors.messages",
            ],
        },
    },
]

WSGI_APPLICATION = "core.wsgi.application"


# Database
# https://docs.djangoproject.com/en/6.0/ref/settings/#databases

DATABASES = {
    "default": {
        "ENGINE": "django.db.backends.sqlite3",
        "NAME": BASE_DIR / "db.sqlite3",
    }
}


# Password validation
# https://docs.djangoproject.com/en/6.0/ref/settings/#auth-password-validators

AUTH_PASSWORD_VALIDATORS = [
    {
        "NAME": "django.contrib.auth.password_validation.UserAttributeSimilarityValidator",
    },
    {
        "NAME": "django.contrib.auth.password_validation.MinimumLengthValidator",
    },
    {
        "NAME": "django.contrib.auth.password_validation.CommonPasswordValidator",
    },
    {
        "NAME": "django.contrib.auth.password_validation.NumericPasswordValidator",
    },
]


# Internationalization
# https://docs.djangoproject.com/en/6.0/topics/i18n/

LANGUAGE_CODE = "ru-ru"
TIME_ZONE = "Europe/Moscow"

USE_I18N = True

USE_TZ = True


# Static files (CSS, JavaScript, Images)
# https://docs.djangoproject.com/en/6.0/howto/static-files/

STATIC_URL = "static/"
STATICFILES_DIRS = [BASE_DIR / "src" / "static"]
TEMPLATES[0]["DIRS"] = [BASE_DIR / "src" / "templates"]

LOGGING: dict[str, Any] = {
    "version": 1,
    "disable_existing_loggers": False,
    "formatters": {
        "default": {
            "format": "%(asctime)s - [%(levelname)s] - %(message)s [class: %(name)s | def: %(funcName)s]"
        }
    },
    "handlers": {
        "debug_file": {
            "class": "logging.FileHandler",
            "filename": build_log_path("DEBUG", "network_chat"),
            "formatter": "default",
            "level": "DEBUG",
        },
        "info_file": {
            "class": "logging.FileHandler",
            "filename": build_log_path("INFO", "network_chat"),
            "formatter": "default",
            "level": "INFO",
        },
        "console": {
            "class": "logging.StreamHandler",
            "formatter": "default",
            "level": "DEBUG",
        },
    },
    "loggers": {
        "tasks.network_chat_task": {
            "handlers": ["debug_file", "info_file", "console"],
            "level": "DEBUG",
            "propagate": False,
        }
    },
}
