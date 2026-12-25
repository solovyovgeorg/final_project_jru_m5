# Task App — микросервисное приложение для управления задачами и дедлайнами

Учебный проект на Spring Boot: три микросервиса (`auth-service`, `task-service`, `deadliner-service`), PostgreSQL, RabbitMQ, nginx и стек наблюдаемости (ELK + Prometheus + Grafana).
Этот ридми сгенерен ИИ, но отредактирован человеком.

## Содержание

- [Архитектура](#архитектура)
- [Структура репозитория](#структура-репозитория)
- [Технологии](#технологии)
- [Быстрый старт](#быстрый-старт)
- [Переменные окружения](#переменные-окружения)
- [HTTP API](#http-api)
- [Асинхронное взаимодействие (RabbitMQ)](#асинхронное-взаимодействие-rabbitmq)
- [Мониторинг и логирование](#мониторинг-и-логирование)
- [Тесты](#тесты)

## Архитектура

```mermaid
flowchart LR
    Client[Клиент] -->|HTTP :8080| Nginx[nginx]
    Nginx -->|/auth/**| Auth[auth-service]
    Nginx -->|/tasks/**| Task[task-service]

    Auth --> AuthDB[(PostgreSQL authdb)]
    Task --> TaskDB[(PostgreSQL taskdb)]
    Deadliner[deadliner-service] --> DeadlinerDB[(PostgreSQL deadlinerdb)]

    Task -->|task.created| Rabbit[(RabbitMQ)]
    Rabbit -->|task.created.queue| Deadliner
    Deadliner -->|task.changestatus| Rabbit
    Rabbit -->|task.changestatus.queue| Task

    Auth -. логи .-> Filebeat
    Task -. логи .-> Filebeat
    Deadliner -. логи .-> Filebeat
    Filebeat --> Logstash --> Elasticsearch --> Kibana
    Prometheus -->|/actuator/prometheus| Auth
    Prometheus -->|/actuator/prometheus| Task
    Grafana --> Prometheus
```

### Сервисы

| Сервис | Назначение | БД | HTTP |
|---|---|---|---|
| **auth-service** | Регистрация, логин, refresh JWT, управление пользователями и ролями (ADMIN) | `authdb` | `/auth/**` через nginx |
| **task-service** | CRUD задач пользователя, transactional outbox для событий создания, смена статусов по событиям из RabbitMQ | `taskdb` | `/tasks/**` через nginx |
| **deadliner-service** | Хранит дедлайны задач, идемпотентно обрабатывает `task.created`, по расписанию архивирует просроченные задачи и отправляет `task.changestatus` | `deadlinerdb` | нет |
| **nginx** | Единая точка входа и проксирование запросов | — | `:8080` |
| **RabbitMQ** | Брокер сообщений между task-service и deadliner-service | — | `:5672`, UI `:15672` |
| **Liquibase** | Миграции схемы БД для каждого сервиса | — | — |

### Схемы БД

- **authdb**: `users`, `roles`, `user_roles`, `jwt` (хэш refresh-токена пользователя). Миграции: `auth-service/changelog/changelog.yaml`.
- **taskdb**: `tasks`, `outbox`. Миграции: `task-service/changelog/changelog.yaml`.
- **deadlinerdb**: `deadlines`, `outbox`, `idempotency` (UUID обработанных событий). Миграции: `deadliner-service/changelog/changelog.yaml`.

### Аутентификация и авторизация

- JWT access-токен живёт 5 минут, refresh-токен — 30 дней.
- В БД хранится SHA-256 хэш refresh-токена; при `/refresh` токен ротируется, старый становится недействительным.
- Роли: `USER` (назначается при регистрации) и `ADMIN`.
- Приложение при запуске инициализирует пользователя со всеми ролями, задается в .env auth-service, по умолчанию admin / admin
- `task-service` валидирует access-токен локально тем же секретом `JWT_ACCESS_SECRET` и достаёт из claims `userId`, `username`, `roles`.

## Структура репозитория

```text
.
├── auth-service/            # сервис аутентификации (Spring Boot)
│   ├── changelog/           # Liquibase-миграции
│   └── src/
├── task-service/            # сервис задач (Spring Boot)
│   ├── changelog/
│   └── src/
├── deadliner-service/       # сервис дедлайнов (Spring Boot)
│   ├── changelog/
│   └── src/
├── configs/                 # конфигурации nginx, Logstash, Filebeat, Prometheus
├── docker-compose.yml       # запуск всего стека
├── openapi.yml              # OpenAPI-спецификация HTTP API
└── README.md
```

## Технологии

- **Java 17**, **Spring Boot 4.2** (Web MVC, Data JPA, Security, Validation, Actuator, AMQP/RabbitMQ)
- **Maven** (в Docker-сборке используется JDK 21)
- **PostgreSQL 16**, **Liquibase 4.29**
- **RabbitMQ 4.0** (topic exchange `task.exchange`)
- **JWT** (`jjwt 0.12.6`), BCrypt
- **nginx**, **Docker Compose**
- **Наблюдаемость**: Micrometer + Prometheus + Grafana, Logback + Logstash + Elasticsearch + Kibana + Filebeat


## Быстрый старт

### Запуск всего стека в Docker

1. Подготовьте файлы окружения. В репозитории есть `auth-service/.env`, `task-service/.env` и `deadliner-service/.env`.  по примеру:

   ```dotenv
   POSTGRES_DB=authdb
   DB_URL=jdbc:postgresql://authdb:5432/authdb
   POSTGRES_USER=auth-service
   POSTGRES_PASSWORD=pass
   LIQUIBASE_COMMAND_URL=jdbc:postgresql://authdb:5432/authdb
   LIQUIBASE_COMMAND_USERNAME=auth-service
   LIQUIBASE_COMMAND_PASSWORD=pass
   LIQUIBASE_COMMAND_CHANGELOG_FILE=changelog.yaml
   LIQUIBASE_SEARCH_PATH=/liquibase/changelog/
   # Base64-секреты длиной не менее 32 байт; access-секрет должен совпадать с task-service
   JWT_ACCESS_SECRET=SGVsbG8gd29ybGQhIEhlbGxvIHdvcmxkISBIZWxsbyB3b3JsZCEgSGVsbG8gd29ybGQhIEhlbGxvIHdvcmxkISBIZWxsbyB3b3JsZCE=
   JWT_REFRESH_SECRET=cmVmcmVzaC1zZWNyZXQtcmVmcmVzaC1zZWNyZXQtcmVmcmVzaC1zZWNyZXQ=
   ```


2. Поднимите стек:

   ```bash
   docker compose up -d --build
   ```

3. Проверьте статус:

   ```bash
   docker compose ps
   curl http://localhost:8080/auth/actuator/health
   ```

4. Остановка:

   ```bash
   docker compose down          # с сохранением данных в volume
   docker compose down -v       # с удалением volume Prometheus/Grafana
   ```

> **Важно:** Доступен фронтенд http://localhost:8080/, фронтенд генерировал ИИ.

> **Важно:** `JWT_ACCESS_SECRET` в `auth-service/.env` и `task-service/.env` должен быть одинаковым, иначе task-service не сможет валидировать access-токены.

### Локальный запуск сервиса

Каждый сервис — самостоятельный Maven-проект. Для локального запуска задайте переменные окружения из его `.env` (см. [Переменные окружения](#переменные-окружения)) и запустите:

docker compose up --build [service_name]

Для `task-service` и `deadliner-service` также нужны доступные PostgreSQL и RabbitMQ. Схема БД должна быть создана через Liquibase (`ddl-auto: validate`).

## Переменные окружения

| Переменная | Где используется | Описание | Пример |
|---|---|---|---|
| `JWT_ACCESS_SECRET` | auth-service, task-service | Base64-секрет для подписи/проверки access-токенов (≥ 32 байт) | `SGVsbG8...` |
| `JWT_REFRESH_SECRET` | auth-service | Base64-секрет для refresh-токенов (≥ 32 байт) | `cmVmcmVzaC...` |
| `DB_URL` | все сервисы | JDBC URL PostgreSQL | `jdbc:postgresql://taskdb:5432/taskdb` |
| `POSTGRES_DB` | все сервисы, контейнеры БД | Имя базы данных | `taskdb` |
| `POSTGRES_USER` | все сервисы, контейнеры БД | Пользователь БД | `task-service` |
| `POSTGRES_PASSWORD` | все сервисы, контейнеры БД | Пароль БД | `pass` |
| `LIQUIBASE_COMMAND_*` | контейнеры Liquibase | Параметры подключения и changelog для миграций | см. `.env` |
| `RABBIT_HOST` | task-service, deadliner-service | Хост RabbitMQ | `rabbitmq` |
| `RABBIT_PORT` | task-service, deadliner-service | Порт RabbitMQ | `5672` |
| `RABBIT_USERNAME` | task-service, deadliner-service | Пользователь RabbitMQ | `rabbituser` |
| `RABBIT_PASSWORD` | task-service, deadliner-service | Пароль RabbitMQ | `rabbitpass` |

## HTTP API

Полная спецификация — в файле [`openapi.yml`](openapi.yml) (OpenAPI 3.0.3).

Базовый URL через nginx: `http://localhost:8080`.

### auth-service (`/auth/**`)

| Метод | Путь | Доступ | Описание |
|---|---|---|---|
| `POST` | `/auth/register` | публичный | Регистрация пользователя (назначается роль `USER`) |
| `POST` | `/auth/login` | публичный | Логин, возвращает `accessToken` и `refreshToken` |
| `POST` | `/auth/refresh` | публичный | Обновление токенов; refresh-токен в `Authorization: Bearer <refreshToken>` |
| `GET` | `/auth/admin/users` | `ADMIN` | Список всех пользователей |
| `GET` | `/auth/admin/users/{id}` | `ADMIN` | Пользователь по id |
| `DELETE` | `/auth/admin/users/{id}` | `ADMIN` | Удалить пользователя |
| `PATCH` | `/auth/admin/users/{id}/roles` | `ADMIN` | Добавить роль (тело — строка, например `admin`) |
| `DELETE` | `/auth/admin/users/{id}/roles` | `ADMIN` | Убрать роль (тело — строка, например `admin`) |

### task-service (`/tasks/**`)

Все эндпоинты требуют заголовок `Authorization: Bearer <accessToken>`.

| Метод | Путь | Доступ | Описание |
|---|---|---|---|
| `GET` | `/tasks/` | `USER` | Задачи текущего пользователя; query-параметр `sortBy`: `createdAt` (по умолчанию), `title`, `taskStatus` |
| `POST` | `/tasks/` | `USER` | Создать задачу (статус `NEW`) и запись в outbox |
| `GET` | `/tasks/{id}` | `USER` (автор задачи) | Получить задачу |
| `DELETE` | `/tasks/{id}` | `USER` (автор задачи) | Удалить свою задачу |
| `DELETE` | `/tasks/admin/{id}` | `ADMIN` | Удалить задачу (администратор) |

### Пример запроса

```bash
# Регистрация
curl -X POST http://localhost:8080/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"name":"alice","password":"secret123","email":"alice@example.com"}'

# Логин
curl -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"name":"alice","password":"secret123"}'

# Создание задачи (подставьте accessToken из ответа логина)
curl -X POST http://localhost:8080/tasks/ \
  -H 'Authorization: Bearer <ACCESS_TOKEN>' \
  -H 'Content-Type: application/json' \
  -d '{"title":"Подготовить отчёт","description":"Сдать до конца месяца","deadline":"2026-12-31T10:00:00Z"}'
```

## Асинхронное взаимодействие (RabbitMQ)

Используется topic exchange **`task.exchange`** и outbox-паттерн (события пишутся в БД в одной транзакции с бизнес-изменением, затем публикуются шедулером раз в секунду).

| Очередь | Routing key | Producer | Consumer | Назначение |
|---|---|---|---|---|
| `task.created.queue` | `task.created` | task-service (`OutboxPublisher`, каждые 1 с) | deadliner-service (`BrokerListener`) | Создание задачи → сохранение дедлайна |
| `task.changestatus.queue` | `task.changestatus` | deadliner-service (`OutboxPublisher`, каждые 1 с) | task-service (`BrokerListener`) | Истечение дедлайна → смена статуса задачи |

### Жизненный цикл задачи

1. Пользователь создаёт задачу → `task-service` в одной транзакции сохраняет `tasks` и `outbox` (У outbox - `PROCESS`, у задачи - статус `NEW`).
2. `OutboxPublisher` в task-service публикует `TaskEvent` в `task.created` и переводит запись outbox в `SENT`.
3. `deadliner-service` получает событие: проверяет UUID в таблице `idempotency` (защита от дублей), сохраняет `deadlines`.
4. `DeadlineScheduller` каждые 10 секунд находит просроченные неархивированные дедлайны (`deadline <= now`, статус не `ARCHIVED`/`EXPIRED`), переводит их в `ARCHIVED` и создаёт запись в `outbox`.
5. `OutboxPublisher` в deadliner-service публикует событие со статусом `EXPIRED` в `task.changestatus`.
6. `task-service` получает событие и обновляет статус задачи в БД.

Статусы задачи (`TaskStatus`): `NEW`, `ACTIVE`, `EXPIRED`, `ARCHIVED`.

## Мониторинг и логирование

| Компонент | URL / доступ | Примечание |
|---|---|---|
| API (nginx) | http://localhost:8080 | `/auth/**` и `/tasks/**` |
| RabbitMQ Management | http://localhost:15672 | `rabbituser` / `rabbitpass` |
| Elasticsearch | http://localhost:9200 | single-node, security отключён |
| Kibana | http://localhost:5601 | логи в индексах `java-logs-<app_name>-YYYY.MM.dd` |
| Prometheus | http://localhost:9090 | скрейпит `/actuator/prometheus` у auth-service и task-service |
| Grafana | http://localhost:3000 | источник данных Prometheus (`http://prometheus:9090`) |

- **Логи**: сервисы пишут структурированный JSON (Logstash Logback Encoder). Filebeat собирает логи контейнеров с меткой `collect_logs: "true"`, отправляет в Logstash, далее в Elasticsearch.
- **Метрики**: Actuator открывает `/actuator/health`, `/actuator/info`, `/actuator/prometheus`. Health-check снаружи: `GET /auth/actuator/health`, `GET /tasks/actuator/health`.
Метрики приложения:
user.jwt.emission - количество выпущенных токенов (access\refresh) auth-service.
user.created - количество созданных пользователей auth-service.
task.event.emission - количество отправленных событий task-service в брокер.
task.event.emission_fault - количество неудачных отправок событий task-service.
task.event.recieved - события полученные из брокера task-service
task.created - создано задач task-service
task.statuschange - количество изменений статуса задачи task-service
deadliner.duplicate_events - количество принятых дублированых событий deadliner
deadliner.event.emission - количество отправленных событий в брокер deadliner
deadliner.event.emission_fault - количество неудачных отправок событий deadliner
deadliner.event.received - количество принятых событий deadliner

## Тесты

Тесты в процессе, нагенерить ИИ не позволила совесть, а руками не успел. Простите :(

