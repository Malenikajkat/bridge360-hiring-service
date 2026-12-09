# Bridge360 Hiring Service

## Описание

Автономный бэкенд-сервис для сопровождения сокращённого процесса международного найма. Сервис позволяет рекрутерам и компаниям-клиентам вести вакансии от создания до согласования кандидата, его выхода на работу и закрытия вакансии.

## Стек

- **Java 17** (без Spring, Quarkus, Micronaut)
- **Maven** для сборки
- **H2** (file-based) как реляционная база данных
- **HikariCP** для пула соединений
- **Jackson** для JSON
- **JDK HttpServer** для REST API
- **JUnit 5 + AssertJ** для тестирования
- **Logback** для логирования

## Архитектура

```
ru.bridge360/
├── App.java                    # Точка входа
├── config/                     # Конфигурация
├── http/                       # HTTP-инфраструктура
├── module/                     # Модули (регистрация маршрутов)
├── api/                        # Обработчики HTTP-запросов
├── service/                    # Бизнес-логика
├── repository/                 # Доступ к данным
├── domain/                     # Доменные модели
├── dto/                        # DTO для API
├── db/                         # Работа с БД
└── common/                     # Общие утилиты
```

## Установка и запуск

### Требования

- Java 17+
- Maven 3.8+

### Сборка

```bash
mvn clean package -DskipTests
```

### Запуск

#### Вариант 1: Только бэкенд

```bash
mvn clean package -DskipTests
java -jar target/bridge360-1.0.0.jar
```

Сервер запустится на `http://localhost:8080`.

#### Вариант 2: Бэкенд + Фронтенд (рекомендуется)

**Шаг 1:** Запуск бэкенда:
```bash
mvn clean package -DskipTests
java -jar target/bridge360-1.0.0.jar
```

**Шаг 2:** Запуск фронтенда (режим разработки):
```bash
cd frontend
npm install
npm run dev
```

Фронтенд запустится на `http://localhost:3000` с авто-проксированием API на бэкенд.

**Шаг 3:** Сборка для продакшена:
```bash
cd frontend
npm run build
```

Файлы автоматически копируются в `src/main/resources/static/` и обслуживаются бэкендом.
java -jar target/bridge360-1.0.0.jar
```

Сервер запустится на `http://localhost:8080`.

### База данных

База данных H2 создаётся автоматически при первом запуске в файле `data/bridge360.mv.db`. Данные сохраняются после перезапуска.

### Тестовые данные

При запуске автоматически создаются две компании:
- **Компания Альфа** (id=1)
- **Компания Бета** (id=2)

## API Документация

### Аутентификация

Для проверки прав используются HTTP-заголовки:
- `X-Role`: `RECRUITER` или `COMPANY`
- `X-Company-Id`: идентификатор компании (обязателен для роли COMPANY)

### Endpoints

#### Компании

| Метод | Путь | Описание |
|-------|------|----------|
| POST | /api/companies | Создать компанию |
| GET | /api/companies | Список всех компаний |

#### Вакансии

| Метод | Путь | Описание |
|-------|------|----------|
| POST | /api/vacancies | Создать вакансию |
| GET | /api/vacancies | Список вакансий |
| GET | /api/vacancies/{id} | Получить вакансию |
| POST | /api/vacancies/{id}/close | Закрыть вакансию |

#### Кандидаты

| Метод | Путь | Описание |
|-------|------|----------|
| POST | /api/candidates | Создать кандидата |
| GET | /api/candidates/{id} | Получить кандидата |

#### Подбор (Matching)

| Метод | Путь | Описание |
|-------|------|----------|
| GET | /api/vacancies/{id}/matching | Оценка кандидатов по вакансии |

#### Кандидатуры (Applications)

| Метод | Путь | Описание |
|-------|------|----------|
| POST | /api/applications | Предложить кандидата |
| GET | /api/applications/{id} | Получить кандидатуру |
| GET | /api/applications/{id}/history | История изменений |
| POST | /api/applications/{id}/decision | Принять/отклонить |
| POST | /api/applications/{id}/offer-confirm | Подтвердить офер |
| POST | /api/applications/{id}/started | Отметить выход на работу |
| GET | /api/vacancies/{vacancyId}/applications | Список кандидатур |

#### Релокация

| Метод | Путь | Описание |
|-------|------|----------|
| GET | /api/applications/{applicationId}/relocation | Чек-лист релокации |
| POST | /api/applications/{applicationId}/relocation/{itemName}/complete | Отметить пункт выполненным |

#### Экспорт

| Метод | Путь | Описание |
|-------|------|----------|
| GET | /api/vacancies/{id}/export-csv | Экспорт кандидатов в CSV |

#### Аналитика

| Метод | Путь | Описание |
|-------|------|----------|
| GET | /api/analytics | Сводная аналитика |
| GET | /api/analytics/per-vacancy | Аналитика по вакансиям |

### Примеры запросов

#### 1. Создание компании

```bash
curl -X POST http://localhost:8080/api/companies \
  -H "Content-Type: application/json" \
  -d '{"name":"Alpha"}'
```

#### 2. Создание вакансии

```bash
curl -X POST http://localhost:8080/api/vacancies \
  -H "Content-Type: application/json" \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1" \
  -d '{"title":"Java Developer","specialization":"Java","minExperienceYears":3,"salaryBudgetMax":200000}'
```

#### 3. Создание кандидата

```bash
curl -X POST http://localhost:8080/api/candidates \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER" \
  -d '{"name":"Ivan","specialization":"Java","experienceYears":4,"salaryExpectation":180000}'
```

#### 4. Подбор кандидатов

```bash
curl http://localhost:8080/api/vacancies/1/matching \
  -H "X-Role: RECRUITER"
```

#### 5. Предложить кандидата

```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER" \
  -d '{"vacancyId":1,"candidateId":1}'
```

#### 6. Подтвердить офер

```bash
curl -X POST http://localhost:8080/api/applications/1/offer-confirm \
  -H "Content-Type: application/json" \
  -H "X-Role: COMPANY" \
  -H "X-Company-Id: 1"
```

#### 7. Отметить выход на работу

```bash
curl -X POST http://localhost:8080/api/applications/1/started \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER"
```

#### 8. Закрыть вакансию

```bash
curl -X POST http://localhost:8080/api/vacancies/1/close \
  -H "Content-Type: application/json" \
  -H "X-Role: RECRUITER"
```

## Статусы

### Вакансия
- `open` — открыта
- `closed` — закрыта

### Кандидатура
- `proposed` — предложена рекрутером
- `accepted` — принята компанией
- `rejected` — отклонена компанией
- `offer_confirmed` — офер подтверждён
- `started` — кандидат вышел на работу

## Переходы между статусами

```
proposed → accepted → offer_confirmed → started
    ↓
rejected (конечный)
```

## Тесты

```bash
mvn test
```

Запускает 12 unit-тестов:
- ApplicationStatusTest — 8 тестов статусных переходов
- MatchingServiceTest — 4 теста алгоритма подбора

## Ошибки

| Код HTTP | Описание |
|----------|----------|
| 400 | Неверный ввод / недопустимый переход |
| 403 | Недостаточно прав |
| 404 | Объект не найден |
| 409 | Конфликт (дублирование) |
| 500 | Внутренняя ошибка |

## Фронтенд (React 18 + Vite)

### Функционал интерфейса

- **Дашборд** — карточки статистики, статусы кандидатур
- **Вакансии** — таблица, создание, закрытие
- **Кандидаты** — таблица, создание
- **Подбор (Matching)** — оценка кандидатов по 3 критериям с баллами и объяснениями
- **Кандидатуры** — воркфлоу: предложить → принять/отклонить → офер → выход на работу
- **История** — таймлайн всех переходов статусов кандидатуры
- **Релокация** — чек-лист с отметкой пунктов
- **Аналитика** — распределение по статусам с визуализацией
- **Переключатель ролей** — рекрутер/компания с выбором компании

### Запуск фронтенда

```bash
cd frontend
npm install
npm run dev
```

Фронтенд откроется на `http://localhost:3000` с авто-проксированием API на бэкенд.

### Сборка для продакшена

```bash
cd frontend
npm run build
```

Файлы автоматически копируются в `src/main/resources/static/` и обслуживаются бэкендом.

## Известные ограничения

- Полноценная аутентификация не реализована (используются заголовки X-Role и X-Company-Id)
- Поиск, фильтрация и пагинация не реализованы
- Сопровождение испытательного срока не входит в scope
