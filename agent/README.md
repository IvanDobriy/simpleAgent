# CLI-агент для User API

Агент принимает одну команду на естественном языке. LangChain4j выбирает инструмент, инструмент вызывает REST API, а CLI печатает полученный JSON.

## Запуск

Нужны JDK 17, запущенный User API и локальная Ollama с моделью `qwen3:4b-instruct`. Проверьте её наличие через `ollama list`. Если модель отсутствует, выполните `ollama pull qwen3:4b-instruct`. В одном терминале из корня репозитория запустите API.

Для контейнерного запуска используйте [Compose из корня проекта](../README.md#запуск-в-docker). Команда передаётся после имени сервиса `agent` в `docker compose run`.

Конфигурация **Agent - Ollama** запускает CLI из IntelliJ IDEA с локальной моделью. [Подключение проектов в IDE](../README.md#запуск-в-intellij-idea).

```bash
cd api
./gradlew bootRun
```

В другом терминале из корня репозитория запустите агент.

```bash
cd agent
./gradlew run --args="покажи информацию о пользователе с id 1"
```

Переменные окружения перечислены в [.env.example](.env.example). Чтобы использовать локальный `.env`, скопируйте шаблон, заполните значения и загрузите файл в текущую оболочку.

```bash
set -a
source .env
set +a
```

| Переменная | Значение по умолчанию |
| --- | --- |
| `OPENAI_API_KEY` | Для локальной Ollama ключ не требуется. Для удалённого провайдера задайте его явно. |
| `OPENAI_MODEL` | `qwen3:4b-instruct` для локальной Ollama, `gpt-4o-mini` для остальных адресов |
| `OPENAI_BASE_URL` | `http://localhost:11434/v1` |
| `USER_API_BASE_URL` | `http://localhost:8080` |

## Команды

Передайте любую фразу из таблицы в `./gradlew run --args="…"`. Глобальный журнал возвращается постранично, по 20 записей с нулевой страницы по умолчанию.

| Пример команды | Эндпоинт |
| --- | --- |
| Зарегистрируй пользователя john с email john@example.com и паролем secret123 | `POST /api/users/register` |
| Покажи пользователя с id 1 | `GET /api/users/1` |
| Покажи пользователя alice | `GET /api/users?username=alice` |
| Заблокируй пользователя 1 | `PATCH /api/users/1/block` |
| Разблокируй пользователя 4 | `PATCH /api/users/4/unblock` |
| Покажи активные услуги пользователя 1 | `GET /api/users/1/services` |
| Назначь пользователю 1 услугу 4 | `POST /api/users/1/services/4` |
| Сними у пользователя 1 услугу 4 | `DELETE /api/users/1/services/4` |
| Покажи каталог услуг | `GET /api/services` |
| Покажи услугу с id 4 | `GET /api/services/4` |
| Покажи журнал действий пользователя 1 | `GET /api/users/1/audit` |
| Покажи действия SERVICE_ADDED пользователя 1, страница 0, размер 10 | `GET /api/audit?action=SERVICE_ADDED&userId=1&page=0&size=10` |

Команда регистрации передаёт пароль провайдеру модели в составе исходной фразы. Для примеров используйте демонстрационный пароль.

## Вывод и коды возврата

Обычный результат занимает четыре строки в STDOUT. `Action` формулирует модель, `Data` содержит тело ответа API. При HTTP 204 значение `Data` пустое. Для форматирования JSON с отступами добавьте `-v` перед командой, например `./gradlew run --args="-v покажи пользователя 1"`.

Пример успешной регистрации на чистой базе.

```text
Status: success
Action: Register user john with email john@example.com
Data: {"id":16,"username":"john","email":"john@example.com","status":"ACTIVE","services":[],"createdAt":"2026-12-09T06:00:00Z","updatedAt":"2026-12-09T06:00:00Z"}
Errors: none
```

Пример для команды `покажи пользователя 999`.

```text
Status: error
Action: Get user by id 999
Data: {}
Errors: HTTP 404: {"timestamp":"2026-12-09T06:00:00Z","status":404,"error":"Not Found","message":"User not found: 999","path":"/api/users/999"}
```

Коды возврата CLI — 0 при успехе, 1 при ошибке API или модели, 2 при отсутствии команды, 3 при ошибке конфигурации. Подсказка по запуску и сообщение об ошибке конфигурации выводятся в STDERR. Gradle сообщает о ненулевом коде дочернего процесса как об ошибке задачи `run`. Чтобы получить код CLI напрямую, запустите установленный скрипт.

```bash
./gradlew installDist
./build/install/user-api-agent/bin/user-api-agent покажи пользователя 1
```

Если инструмент не выбран, проверьте настройки ключа, адреса и модели. Убедитесь, что модель поддерживает вызов инструментов, и явно укажите нужные ID или имя пользователя. При ошибке подключения к User API убедитесь, что приложение запущено и доступно по `USER_API_BASE_URL`.

## Запуск через Ollama с явным выбором модели

При запущенных Ollama на порту 11434 и User API на порту 8080 выполните из корня репозитория:

```bash
cd agent
OPENAI_BASE_URL=http://127.0.0.1:11434/v1 \
OPENAI_MODEL=qwen3:4b \
OPENAI_API_KEY=ollama \
JAVA_HOME="$HOME/.sdkman/candidates/java/17.0.14-jbr" \
  ./gradlew run --args="покажи пользователя с id 1"
```

Укажите свой путь к JDK 17 или уберите строку `JAVA_HOME`, если он уже настроен. Значение `ollama` служит заглушкой для OpenAI-совместимого клиента. На демонстрационной базе команда возвращает `Status: success` и данные Alice с тремя услугами.

## Другой сервер модели

Для другой установленной модели Ollama с поддержкой инструментов задайте её имя в `OPENAI_MODEL`. Для удалённого провайдера явно задайте `OPENAI_BASE_URL`, `OPENAI_MODEL` и `OPENAI_API_KEY`.
