# SimpleAgent

CLI-агент для управления пользователями и услугами командами на естественном языке. Агент выбирает инструмент через LangChain4j, отправляет запрос к REST API и выводит результат.

| Модуль | Назначение |
| --- | --- |
| [`api`](api/README.md) | REST API на Spring Boot с SQLite и миграциями Flyway. Регистрация, блокировка, назначение услуг и аудит. |
| [`agent`](agent/README.md) | Java CLI для работы с API через OpenAI или OpenAI-совместимый endpoint, например Ollama. |

## Быстрый запуск

Используйте JDK 17 для обоих модулей. Gradle Wrapper входит в каждый модуль.

1. В первом терминале запустите API из корня репозитория.

   ```bash
   cd api
   ./gradlew bootRun
   ```

   API слушает порт `8080`. При первом запуске Flyway создаёт схему в `api/data/users.db` и загружает демонстрационные данные.

2. Во втором терминале проверьте API.

   ```bash
   curl -fsS http://localhost:8080/api/users/1
   ```

   Ответ содержит пользователя `alice` со статусом `ACTIVE` и тремя активными услугами.

3. Из корня репозитория запустите CLI с ключом OpenAI.

   ```bash
   cd agent
   export OPENAI_API_KEY='<ваш ключ>'
   ./gradlew run --args="покажи пользователя с id 1"
   ```

   CLI выводит четыре поля в фиксированном порядке: `Status`, `Action`, `Data` и `Errors`. Настройки Ollama и примеры команд есть в [документации агента](agent/README.md).

## Тесты API

Из корня репозитория выполните `cd api && ./gradlew test`. Интеграционные тесты используют отдельную SQLite в памяти.

## Запуск в Docker

Из корня репозитория соберите образы и запустите API.

```bash
docker compose --profile cli build
docker compose up -d --wait api
curl -fsS http://localhost:8080/api/users/1
```

Для агента задайте `OPENAI_API_KEY` в окружении или в корневом файле `.env`. В этом же файле можно указать `OPENAI_MODEL` и `OPENAI_BASE_URL`.

```bash
docker compose run --rm -T agent "покажи пользователя с id 1"
```

Compose запускает агент на одну команду и дожидается готовности API. Внутри сети Compose агент обращается к `http://api:8080`. Если порт 8080 уже занят, задайте `API_PORT=8081` в окружении или в корневом `.env` и проверяйте API через `http://localhost:8081`.

Для Ollama на хосте укажите `OPENAI_BASE_URL=http://host.docker.internal:11434/v1`, `OPENAI_MODEL=llama3.1` и `OPENAI_API_KEY=ollama`. Ollama должна быть доступна контейнеру по этому адресу.

`docker compose logs api` показывает журнал API. `docker compose down` останавливает сервисы, а именованный том `api-data` сохраняет SQLite между запусками.

## Контекст разработки

[Memory Bank](memory-bank/README.md) содержит архитектурные решения, контракты API и CLI и результаты проверок.
