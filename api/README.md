# User API

REST API на Java 17, Spring MVC и Spring Data JPA. Flyway создаёт схему SQLite и загружает демонстрационные данные при первом запуске.

## Запуск

Из корня репозитория выполните `cd api && ./gradlew bootRun`. Используйте JDK 17 для запуска Gradle. Приложение слушает порт 8080 и автоматически создаёт файл `./data/users.db` относительно папки `api`.

Из папки `api` запустите интеграционные тесты командой `./gradlew test`. Тесты используют отдельную SQLite в памяти.

Для контейнерного запуска используйте [Compose из корня проекта](../README.md#запуск-в-docker). База внутри контейнера хранится в `/app/data/users.db` на именованном томе.

Конфигурация **API** запускает `bootRun` из IntelliJ IDEA. [Подключение проектов в IDE](../README.md#запуск-в-intellij-idea).

## Эндпоинты

| Метод | Путь | Результат |
| --- | --- | --- |
| POST | `/api/users/register` | 201, новый пользователь |
| GET | `/api/users/{id}` | 200, пользователь и активные назначения |
| GET | `/api/users?username=alice` | 200, пользователь по имени |
| PATCH | `/api/users/{id}/block` | 200, статус `BLOCKED` |
| PATCH | `/api/users/{id}/unblock` | 200, статус `ACTIVE` |
| GET | `/api/services` | 200, каталог услуг |
| GET | `/api/services/{id}` | 200, услуга из каталога |
| GET | `/api/users/{id}/services` | 200, активные назначения |
| POST | `/api/users/{id}/services/{serviceId}` | 201, назначенная услуга |
| DELETE | `/api/users/{id}/services/{serviceId}` | 204, назначение снято |
| GET | `/api/users/{id}/audit` | 200, журнал пользователя |
| GET | `/api/audit` | 200, страница журнала |

Для общего журнала можно указать `page` (с нуля), `size`, `sort`, `action` и `userId`. По умолчанию записи идут от новых к старым, по 20 на страницу.

API возвращает 400 при ошибке валидации или попытке назначить неактивную услугу, 404 для отсутствующего ресурса или активного назначения и 409 при дубликате имени или email, повторной смене на текущий статус или дубликате активного назначения. При снятии услуги запись остаётся в базе с датой снятия.

## Демонстрационные пользователи

Пароль всех демонстрационных пользователей — `password`. Их email имеет вид `<username>@example.com`.

| ID | Username | Статус | Активные услуги | Снятые услуги |
| --- | --- | --- | --- | --- |
| 1 | alice | ACTIVE | SMS, CALL, DATA | — |
| 2 | bob | ACTIVE | SMS, DATA | ROAMING |
| 3 | charlie | ACTIVE | CALL, VOICEMAIL, ROAMING | — |
| 4 | dave | BLOCKED | SMS, DATA | — |
| 5 | eve | ACTIVE | CALL | — |
| 6 | frank | ACTIVE | DATA, ROAMING | — |
| 7 | grace | ACTIVE | VOICEMAIL | — |
| 8 | henry | BLOCKED | SMS | CALL |
| 9 | irene | ACTIVE | CALLER_ID | — |
| 10 | jack | ACTIVE | SMS, CALL | — |
| 11 | kate | ACTIVE | DATA | — |
| 12 | leo | BLOCKED | — | — |
| 13 | mona | ACTIVE | CALLER_ID | — |
| 14 | nick | ACTIVE | VOICEMAIL, ROAMING | — |
| 15 | olga | BLOCKED | — | — |

## Примеры запросов

Запустите приложение и выполните команды в другом терминале.

```bash
curl -i -X POST http://localhost:8080/api/users/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"newuser","email":"newuser@example.com","password":"example-password"}'

curl -fsS http://localhost:8080/api/users/1
curl -fsS 'http://localhost:8080/api/users?username=alice'
curl -fsS http://localhost:8080/api/users/4
curl -fsS http://localhost:8080/api/users/1/audit
curl -fsS 'http://localhost:8080/api/audit?action=BLOCK&userId=4&page=0&size=10'

curl -i -X POST http://localhost:8080/api/users/1/services/4
curl -i -X DELETE http://localhost:8080/api/users/1/services/4
```

## Проверки SQLite

Выполните из папки `api` после первого запуска приложения.

```bash
sqlite3 ./data/users.db "SELECT COUNT(*) FROM users;"
sqlite3 ./data/users.db "SELECT username, status FROM users ORDER BY id;"
sqlite3 ./data/users.db "SELECT u.username, s.code, us.active FROM user_services us JOIN users u ON u.id=us.user_id JOIN service_catalog s ON s.id=us.service_id ORDER BY u.id;"
sqlite3 ./data/users.db "SELECT action, COUNT(*) FROM user_audit_log GROUP BY action;"
```
