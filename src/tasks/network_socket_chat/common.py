"""Общие утилиты для клиент-серверного чата.

Модуль отвечает за единообразное логирование в `file.log`.
Лог-файл создаётся автоматически и всегда открывается в режиме добавления.
"""

from __future__ import annotations

import logging
from pathlib import Path

BASE_DIR: Path = Path(__file__).resolve().parents[3]
LOG_FILE_PATH: Path = BASE_DIR / "file.log"


def get_file_logger(logger_name: str) -> logging.Logger:
    """Возвращает логгер, пишущий события в `file.log`.

    Для защиты от дублирования записей хендлер создаётся только один раз
    на каждый именованный логгер.
    """
    logger: logging.Logger = logging.getLogger(logger_name)
    logger.setLevel(logging.INFO)
    logger.propagate = False

    if logger.handlers:
        return logger

    formatter = logging.Formatter(
        "%(asctime)s - [%(levelname)s] - %(message)s [class: %(name)s | def: %(funcName)s]"
    )
    file_handler = logging.FileHandler(LOG_FILE_PATH, mode="a", encoding="utf-8")
    file_handler.setFormatter(formatter)
    file_handler.setLevel(logging.INFO)
    logger.addHandler(file_handler)
    return logger

