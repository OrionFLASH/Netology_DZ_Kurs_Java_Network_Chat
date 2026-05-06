# Netology DZ Project

Учебный проект для выполнения заданий Нетологии с раздельной реализацией задач.

В репозитории реализованы:
- веб-задача на Django: `src/tasks/network_chat_task/`;
- консольная задача по сетевому чату: `src/tasks/network_socket_chat/`.

## Структура проекта

- `src/core/` — настройки Django и общая маршрутизация.
- `src/tasks/network_chat_task/` — веб-чат (модель, форма, view, urls, тесты).
- `src/tasks/network_socket_chat/` — сетевой чат:
  - `server.py` — TCP-сервер;
  - `client.py` — TCP-клиент;
  - `common.py` — общий логгер в `file.log`.
- `src/Tests/` — модульные тесты отдельных задач.
- `Docs/` — материалы и отчёты по соответствию.
- `config.json` — конфигурация для Django и сетевого чата.
- `ROADMAP.md` — дорожная карта и статусы.
- `file.log` — общий файл логирования для серверной и клиентской частей сетевого чата (создаётся автоматически).

## Конфигурация `config.json`

```json
{
  "django": {
    "secret_key": "replace-me-with-your-secret-key",
    "debug": true,
    "allowed_hosts": ["127.0.0.1", "localhost"]
  },
  "server": {
    "host": "127.0.0.1",
    "port": 8000
  },
  "network_chat": {
    "host": "127.0.0.1",
    "port": 5050
  }
}
```

## Реализация сетевого чата (полное соответствие требованию)

- каждое отправленное и полученное сообщение записывается в `file.log`;
- сервер и клиенты используют один и тот же файл `file.log` (режим дозаписи);
- при каждом запуске сервера/клиента в `file.log` добавляются новые записи, старые не удаляются;
- выход из чата выполняется по команде `exit` в клиенте;
- формат логов включает дату, уровень и контекст функции.

### Ключевые функции

- `get_file_logger(logger_name: str) -> logging.Logger` в `common.py`:
  - создаёт `FileHandler` с `mode="a"` для `file.log`.
- `ChatServer.start() -> None` в `server.py`:
  - запускает сервер, принимает клиентов и пишет событие старта в лог.
- `ChatServer._handle_client(...) -> None`:
  - принимает сообщение от клиента, пишет событие "получено сообщение".
- `ChatServer._broadcast(...) -> None`:
  - рассылает сообщение другим участникам, пишет событие "сообщение отправлено".
- `ChatClient.send_message(text: str) -> None` в `client.py`:
  - при `exit` завершает клиента;
  - при обычном тексте отправляет сообщение и логирует отправку.
- `ChatClient._receive_loop() -> None`:
  - принимает сообщения от сервера и логирует получение.

## Установка

1. `python3 -m venv .venv`
2. `source .venv/bin/activate`
3. `pip install -r requirements.txt`
4. `python src/manage.py migrate`

## Запуск

### Django часть

- `python src/manage.py runserver 127.0.0.1:8000`
- URL: `http://127.0.0.1:8000/`

### Сетевой чат

1. Терминал 1:
   - `PYTHONPATH=src .venv/bin/python src/tasks/network_socket_chat/server.py`
2. Терминал 2:
   - `PYTHONPATH=src .venv/bin/python src/tasks/network_socket_chat/client.py`
3. Терминал 3 (второй участник):
   - `PYTHONPATH=src .venv/bin/python src/tasks/network_socket_chat/client.py`
4. Для выхода в любом клиенте:
   - `exit`

## Тестирование

Автотесты:
- Django: `python src/manage.py test tasks.network_chat_task -v 2`
- Сетевой чат: `PYTHONPATH=src .venv/bin/python -m unittest src.Tests.test_network_socket_chat -v`

Ручные сценарии сетевого чата:
1. Запустить сервер и минимум двух клиентов.
2. Отправить сообщение от клиента A.
3. Проверить, что клиент B получил сообщение.
4. Проверить, что в `file.log` появились записи о запуске, отправке и получении.
5. Ввести `exit` и убедиться в корректном завершении клиента и записи события в лог.

## Правила сопровождения

- каждую новую задачу размещать в отдельной папке в `src/tasks/`;
- не смешивать реализации разных заданий;
- все изменяемые параметры хранить в `config.json`;
- применять аннотации типов в ключевых функциях;
- документировать нетривиальную логику комментариями и docstring;
- перед коммитом запускать автотесты и проверять логи.
