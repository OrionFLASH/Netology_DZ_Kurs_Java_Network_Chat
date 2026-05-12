# Учебный сетевой и веб-чат (Java)

Реализация в каталоге **`Netology_Java_Network_Chat/`**: веб-интерфейс на Spring Boot и консольный TCP-чат с общим логом `file.log`.

## Состав

- **Веб-чат**: Spring Boot 3, Spring MVC, Thymeleaf, JPA (H2 в файле `./data/`), валидация формы, редирект после успешной отправки, сортировка сообщений по убыванию времени создания.
- **TCP-чат**: многопоточный сервер, консольный клиент, рассылка сообщения всем подключённым, кроме отправителя; выход по команде **`/exit`** (по заданию Нетологии), также принимается `exit`.
- **Логирование**:
  - сетевой чат — дописывание в `file.log` в корне проекта (UTF-8);
  - веб-чат — файлы в каталоге `log/` с именами вида `Уровень_тема_ГГГГММДД_ЧЧ.log` (например, `DEBUG_network_chat_20260513_12.log`).

## Структура каталога

| Путь | Назначение |
|------|------------|
| `src/main/java/com/netology/chat/` | точка входа Spring Boot |
| `.../config/` | загрузка `config.json`, `EnvironmentPostProcessor` |
| `.../socket/` | TCP-сервер, клиент, логгер сокета |
| `.../web/` | сущность JPA, репозиторий, контроллер, форма |
| `src/main/resources/templates/` | шаблоны Thymeleaf |
| `src/main/resources/static/css/` | стили страницы чата |
| `src/test/java/` | JUnit 5, Spring Boot Test, MockMvc |

## Файл `config.json`

Параметры, которые обычно меняют при развёртывании:

```json
{
  "web": {
    "host": "127.0.0.1",
    "port": 8080
  },
  "network_chat": {
    "host": "127.0.0.1",
    "port": 5050
  }
}
```

- **`web`** — адрес и порт встроенного HTTP-сервера Spring Boot.
- **`network_chat`** — адрес и порт TCP-сервера чата (используют `ChatServerApp` и `ChatClientApp`).

## Требования

- JDK 17 или новее  
- Apache Maven 3.9+

## Сборка и тесты

Из каталога `Netology_Java_Network_Chat/`:

```bash
mvn test
```

## Запуск веб-чата

```bash
cd Netology_Java_Network_Chat
mvn spring-boot:run
```

Откройте в браузере: `http://127.0.0.1:8080/` (порт из `config.json`, секция `web`).

## Запуск TCP-чата

В отдельных терминалах, из каталога `Netology_Java_Network_Chat/`:

1. Сервер:

```bash
mvn -q exec:java -Dexec.mainClass=com.netology.chat.socket.ChatServerApp
```

2. Клиент (один или несколько):

```bash
mvn -q exec:java -Dexec.mainClass=com.netology.chat.socket.ChatClientApp
```

В клиенте для выхода введите **`/exit`** (или `exit`).

## Ручная проверка TCP-чата

1. Запустить сервер и не менее двух клиентов.  
2. Отправить текст с клиента A — на клиенте B сообщение должно появиться в консоли.  
3. Убедиться, что в `file.log` появляются записи о запуске, отправке и получении.  
4. Ввести **`/exit`** — клиент завершается, в лог пишется отключение.

## История версий

- **1.0.0** — первый релиз: веб-чат на Spring Boot, TCP-чат, тесты, документация.
