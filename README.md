# SimpleAgent

CLI-агент для управления пользователями и услугами командами на естественном языке. Агент выбирает инструмент через LangChain4j, отправляет запрос к REST API и выводит результат.

| Модуль | Назначение |
| --- | --- |
| [`api`](api/README.md) | REST API на Spring Boot с SQLite и миграциями Flyway. Регистрация, блокировка, назначение услуг и аудит. |
| [`agent`](agent/README.md) | Java CLI для работы с API через локальную Ollama. Можно явно настроить другой OpenAI-совместимый сервер. |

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

3. Запустите Ollama и убедитесь, что модель есть в `ollama list`. При необходимости загрузите её командой `ollama pull qwen3:4b-instruct`. Затем запустите CLI из корня репозитория.

   ```bash
   cd agent
   ./gradlew run --args="покажи пользователя с id 1"
   ```

   CLI выводит четыре поля в фиксированном порядке: `Status`, `Action`, `Data` и `Errors`. Настройки Ollama и примеры команд есть в [документации агента](agent/README.md).

## Запуск в IntelliJ IDEA

Откройте корень репозитория и подключите `api/build.gradle.kts` и `agent/build.gradle.kts` через **Link Gradle Project**. В настройках Gradle выберите JDK 17 для обеих сборок.

В списке конфигураций запуска выберите **API**. Если API уже доступен на порту 8080, этот шаг можно пропустить. Затем при запущенной Ollama выберите **Agent - Ollama**. Чтобы изменить запрос, откройте **Run → Edit Configurations → Agent - Ollama** и замените текст внутри `--args` в поле **Run**.

## Тесты API

Из корня репозитория выполните `cd api && ./gradlew test`. Интеграционные тесты используют отдельную SQLite в памяти.

## Запуск в Docker

Из корня репозитория соберите образы и запустите API.

```bash
docker compose --profile cli build
docker compose up -d --wait api
curl -fsS http://localhost:8080/api/users/1
```

Агент в контейнере использует Ollama на хосте по адресу `http://host.docker.internal:11434/v1`. При необходимости переопределите `OPENAI_MODEL` и `OPENAI_BASE_URL` в окружении или корневом `.env`.

```bash
docker compose run --rm -T agent "покажи пользователя с id 1"
```

Compose запускает агент на одну команду и дожидается готовности API. Внутри сети Compose агент обращается к `http://api:8080`. Если порт 8080 уже занят, задайте `API_PORT=8081` в окружении или в корневом `.env` и проверяйте API через `http://localhost:8081`.

На Linux Ollama, слушающая только `127.0.0.1`, недоступна с адреса Docker-шлюза. В таком случае запустите агент через Gradle на хосте. Он может обращаться к API из Compose через опубликованный порт.

`docker compose logs api` показывает журнал API. `docker compose down` останавливает сервисы, а именованный том `api-data` сохраняет SQLite между запусками.

## Контекст разработки

[Memory Bank](memory-bank/README.md) содержит архитектурные решения, контракты API и CLI и результаты проверок.
