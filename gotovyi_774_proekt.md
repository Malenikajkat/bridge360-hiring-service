# Bridge360: готовый проект по шагам

Этот документ описывает основной вариант проекта **без фронтенда**: чистый Java-бэкенд для кейса Bridge360. Фронтенд можно добавить позже отдельной папкой `frontend/`, но для сдачи достаточно бэкенда.

## 0. Что важно знать до старта

- В подробном ТЗ запрещены Spring Framework, Spring Boot, Quarkus, Micronaut и аналогичные серверные фреймворки.
- Разрешены библиотеки для JSON, баз данных (включая ORM), логирования и тестирования.
- Пользовательский интерфейс не требуется. Проверка через curl, Postman или автотесты.
- Дополнительные задания CSV и аналитика по вакансиям не дают баллов. Максимум можно получить без них.
- Данные должны сохраняться после перезапуска.

Стек проекта:

- Java 17, Maven.
- JDK `com.sun.net.httpserver.HttpServer`.
- Jackson, JDBC, HikariCP, H2 file, JUnit 5, AssertJ, Logback.

### 0.1. Соответствие ТЗ

| Требование ТЗ | Где реализовано |
|---|---|
| 13 обязательных операций | module, api, service, repository |
| Две роли и доступ | RequestContext, AccessGuard, проверки владения |
| Matching 0-3 с объяснениями | MatchingService, MatchingDtos |
| Статусы и история | ApplicationService, ApplicationStatus, HistoryRepository |
| Чек-лист релокации | RelocationService, RelocationRepository |
| Сводная аналитика | AnalyticsService |
| Сохранность после перезапуска | H2 file, SchemaInitializer |
| Запрет Spring/Quarkus/Micronaut | JDK HttpServer и разрешённые библиотеки |
| Тесты | 11 основных, 13 с бонусом |
| Документация | README, docs, ADR |
| Защита | 7 минут выступления, 7 минут вопросов |

## 1. Создание репозитория на GitHub

**Название репозитория:** `bridge360-hiring-service`

**Description:** 

На английском:
`International hiring and relocation service: vacancies, candidates, matching, offers, relocation checklist and analytics. Plain Java 17, no Spring.`

На руссском:
`Сервис сопровождения международного найма: вакансии, кандидаты, подбор, офер, релокация и аналитика. Чистая Java 17 без Spring.`

Рекомендации:

- Видимость: private, но добавьте ментора и проверяющего в collaborators. Если платформа требует публичную ссылку, сделайте public.
- Не добавляйте README при создании: мы запушим свой.
- Добавьте `.gitignore` для Java/Maven.
- Защитите `main`: require pull request, 1 approval, CI must pass.
- Создайте labels: `feature`, `bug`, `docs`, `test`, `infra`.
- Создайте issues на 13 обязательных операций и 12 проверочных сценариев.

Начальные команды:

```bash
git init
git branch -M main
git remote add origin git@github.com:<org>/bridge360-hiring-service.git
git add .
git commit -m "chore: initialize repository"
git push -u origin main
```

## 2. Ветки и PR

| Шаг | Ветка | Название PR | Коммит |
|---|---|---|---|
| 0 | `main` | - | `chore: initialize repository` |
| 1 | `feature/00-project-skeleton` | `[00] Project skeleton: Maven, HTTP server, config, health` | `feat: add project skeleton and HTTP server` |
| 2 | `feature/01-db-schema` | `[01] Database schema, H2, transactions and seed companies` | `feat: add database schema and transaction infrastructure` |
| 3 | `feature/02-vacancy-candidate` | `[02] Vacancy and candidate CRUD with access control` | `feat: add vacancy and candidate CRUD` |
| 4 | `feature/03-matching` | `[03] Matching by specialization, experience and salary` | `feat: add candidate matching` |
| 5 | `feature/04-application-flow` | `[04] Applications: propose, accept, reject, history` | `feat: add application workflow` |
| 6 | `feature/05-offer-relocation` | `[05] Offer confirmation and relocation checklist` | `feat: add offer confirmation and relocation checklist` |
| 7 | `feature/06-analytics` | `[06] Summary analytics` | `feat: add summary analytics` |
| 8 | `feature/07-tests-docs-demo` | `[07] Integration tests, API docs, demo and CI` | `test: add integration tests and docs` |
| optional | `feature/08-csv-analytics` | `[08] Optional CSV and per-vacancy analytics` | `feat: add optional analytics` |
| optional | `feature/09-frontend-demo` | `[09] Optional demo frontend` | `feat: add demo frontend` |

Правило: каждая ветка создаётся от актуальной `main` после мержа предыдущего шага. Перед PR сделайте `git rebase main`.

### Как выполнить шаг

~~~bash
git checkout main
git pull --rebase
git checkout -b feature/00-project-skeleton
# создайте файлы из шага
mvn test
git add .
git commit -m "feat: add project skeleton and HTTP server"
git push -u origin feature/00-project-skeleton
~~~

Затем откройте PR в main. В описании PR укажите:

- что сделано;
- как проверить curl-командой;
- какие тесты добавлены;
- какие ограничения остались.

Чек-лист PR:

- [ ] mvn test проходит.
- [ ] В PR только файлы этого шага.
- [ ] Нет изменений в чужих файлах без ревью.
- [ ] Название PR совпадает с таблицей.
- [ ] Ветка перебазирована на main.
- [ ] CI зелёный.

## 3. Команда на 6 человек

| Человек | Зона | Шаги |
|---|---|---|
| P1 | Тимлид, HTTP core, интеграция, CI, ревью | 1, 2, 8 |
| P2 | БД, репозитории, транзакции, seed | 2, 8 |
| P3 | Вакансии и кандидаты | 3 |
| P4 | Matching | 4 |
| P5 | Кандидатуры, статусы, история, релокация | 5, 6 |
| P6 | Аналитика, тесты, документация, демо | 7, 8 |

| Шаг | Исполнитель |
|---|---|
| 1. Каркас | P1 |
| 2. База и транзакции | P1 + P2 |
| 3. Вакансии и кандидаты | P3 |
| 4. Matching | P4 |
| 5. Кандидатуры и история | P5 |
| 6. Релокация | P5 |
| 7. Аналитика | P6 |
| 8. Тесты, документация, демо | P1 + P2 + P6 |
| 18. Бонус | P6 |

После шага 2 P3, P4 и P5 могут работать параллельно в своих ветках. P4 может начать с unit-тестов matching на доменных записях. P5 может начать со статусной машины. P6 после шага 2 делает тест-харнесс.

Правила, чтобы не мешать друг другу:

- `App.java` меняется только на шаге 2, дальше он стабилен.
- Каждая фича регистрирует маршруты в своём `Module`.
- `pom.xml` меняет только P1.
- Миграции и seed меняет только P2.
- `README.md` и `docs/` ведёт P6, остальные присылают свои разделы через PR.
- Тест-харнесс (`ApiTestServer`, `TestData`, `HttpClientHelper`) ведёт P6.
- Перед PR: `git rebase main`, `mvn test`, один approval.



### 3.1. Структура проекта

Основной вариант: только бэкенд, без фронтенда. Фронтенд можно добавить позже отдельной папкой frontend/, не меняя бэкенд.

~~~text
bridge360/
├── pom.xml
├── Dockerfile
├── src/
│   ├── main/
│   │   ├── java/ru/bridge360/
│   │   │   ├── App.java
│   │   │   ├── config/
│   │   │   │   ├── AppConfig.java
│   │   │   │   └── DataSourceFactory.java
│   │   │   ├── http/
│   │   │   │   ├── AppContext.java
│   │   │   │   ├── HttpServerApp.java
│   │   │   │   ├── Router.java
│   │   │   │   ├── Route.java
│   │   │   │   ├── RouteMatch.java
│   │   │   │   ├── Request.java
│   │   │   │   ├── Response.java
│   │   │   │   ├── RequestContext.java
│   │   │   │   ├── Json.java
│   │   │   │   ├── Handler.java
│   │   │   │   └── ErrorHandler.java
│   │   │   ├── module/
│   │   │   │   ├── Module.java
│   │   │   │   ├── VacancyModule.java
│   │   │   │   ├── CandidateModule.java
│   │   │   │   ├── MatchingModule.java
│   │   │   │   ├── ApplicationModule.java
│   │   │   │   ├── RelocationModule.java
│   │   │   │   └── AnalyticsModule.java
│   │   │   ├── api/
│   │   │   │   ├── VacancyHandler.java
│   │   │   │   ├── CandidateHandler.java
│   │   │   │   ├── MatchingHandler.java
│   │   │   │   ├── ApplicationHandler.java
│   │   │   │   ├── RelocationHandler.java
│   │   │   │   └── AnalyticsHandler.java
│   │   │   ├── service/
│   │   │   │   ├── AccessGuard.java
│   │   │   │   ├── VacancyService.java
│   │   │   │   ├── CandidateService.java
│   │   │   │   ├── MatchingService.java
│   │   │   │   ├── ApplicationService.java
│   │   │   │   ├── RelocationService.java
│   │   │   │   └── AnalyticsService.java
│   │   │   ├── repository/
│   │   │   │   ├── CompanyRepository.java
│   │   │   │   ├── VacancyRepository.java
│   │   │   │   ├── CandidateRepository.java
│   │   │   │   ├── ApplicationRepository.java
│   │   │   │   ├── HistoryRepository.java
│   │   │   │   └── RelocationRepository.java
│   │   │   ├── domain/
│   │   │   │   ├── Company.java
│   │   │   │   ├── Vacancy.java
│   │   │   │   ├── Candidate.java
│   │   │   │   ├── Application.java
│   │   │   │   ├── ApplicationHistory.java
│   │   │   │   ├── RelocationItem.java
│   │   │   │   ├── VacancyStatus.java
│   │   │   │   ├── ApplicationStatus.java
│   │   │   │   └── Role.java
│   │   │   ├── dto/
│   │   │   │   ├── VacancyDtos.java
│   │   │   │   ├── CandidateDtos.java
│   │   │   │   ├── MatchingDtos.java
│   │   │   │   ├── ApplicationDtos.java
│   │   │   │   ├── RelocationDtos.java
│   │   │   │   └── AnalyticsDtos.java
│   │   │   ├── db/
│   │   │   │   ├── DataAccessException.java
│   │   │   │   ├── SqlFunction.java
│   │   │   │   ├── TransactionTemplate.java
│   │   │   │   └── SchemaInitializer.java
│   │   │   └── common/
│   │   │       ├── error/
│   │   │       │   ├── ApiException.java
│   │   │       │   ├── BadRequestException.java
│   │   │       │   ├── ForbiddenException.java
│   │   │       │   ├── NotFoundException.java
│   │   │       │   ├── ConflictException.java
│   │   │       │   └── ErrorResponse.java
│   │   │       └── validation/
│   │   │           └── Validator.java
│   │   └── resources/
│   │       ├── config.properties
│   │       ├── db/
│   │       │   ├── schema.sql
│   │       │   └── seed.sql
│   │       └── logback.xml
│   └── test/java/ru/bridge360/
│       ├── unit/
│       │   ├── MatchingServiceTest.java
│       │   └── ApplicationStatusTest.java
│       ├── integration/
│       │   ├── ApiTestServer.java
│       │   ├── MatchingApiTest.java
│       │   ├── ApplicationFlowApiTest.java
│       │   ├── AccessControlApiTest.java
│       │   ├── AnalyticsApiTest.java
│       │   └── PersistenceRestartTest.java
│       └── support/
│           ├── TestData.java
│           └── HttpClientHelper.java
├── docs/
│   ├── architecture.md
│   ├── database.md
│   ├── api.md
│   ├── test-scenarios.md
│   ├── test-results.md
│   ├── demo.md
│   └── adr/
│       ├── 0001-no-framework.md
│       ├── 0002-header-roles.md
│       ├── 0003-jdbc-transactions.md
│       └── 0004-h2-file.md
├── scripts/
│   ├── run.sh
│   ├── demo.sh
│   └── reset-db.sh
├── postman/
│   └── Bridge360.postman_collection.json
├── .github/workflows/ci.yml
├── .gitignore
├── .env.example
└── README.md
~~~

В бонусной ветке дополнительно появляются CsvExportApiTest, PerVacancyAnalyticsApiTest и методы в ApplicationRepository и ApplicationService. В основной структуре выше их нет, потому что основной вариант сдаётся без бонуса.

### 3.2. Зоны ответственности

| Человек | Зона | Первый результат |
|---|---|---|
| P1 | HTTP core, App.java, config, common, CI, интеграция | Каркас сервера, роутер, ошибки, health |
| P2 | db, repository, schema.sql, seed.sql, транзакции | Схема БД, компании C1/C2, транзакции |
| P3 | VacancyHandler, CandidateHandler, VacancyService, CandidateService | CRUD вакансий и кандидатов |
| P4 | MatchingHandler, MatchingService, DTO matching, тесты | Подбор с баллами и объяснениями |
| P5 | ApplicationHandler, RelocationHandler, ApplicationService, RelocationService | Сквозной процесс найма и чек-лист |
| P6 | AnalyticsHandler, AnalyticsService, тест-харнесс, docs, demo | Аналитика, 12 сценариев, README, демо |

### 3.3. Как пушить и не мешать друг другу

Главный приём: каждая фича регистрирует маршруты сама, а App.java только собирает модули.

~~~java
public interface Module {
    void register(Router router, AppContext context);
}
~~~

~~~java
public final class VacancyModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        VacancyRepository vacancyRepository = new VacancyRepository(context.dataSource());
        CompanyRepository companyRepository = new CompanyRepository(context.dataSource());
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        VacancyService service = new VacancyService(
                vacancyRepository,
                companyRepository,
                applicationRepository,
                context.transactionTemplate());
        VacancyHandler handler = new VacancyHandler(service);

        router.add("POST", "/api/vacancies", handler::create);
        router.add("GET", "/api/vacancies", handler::list);
        router.add("GET", "/api/vacancies/{id}", handler::get);
        router.add("POST", "/api/vacancies/{id}/close", handler::close);
    }
}
~~~

Важно: в этом проекте Router использует add("POST", ...), а не post/get. AppContext содержит dataSource, transactionTemplate и config. JSON работает через статический Json, а не через context.json(). VacancyHandler создаётся с одним аргументом сервиса.

Схема и seed в основном варианте лежат в src/main/resources/db/schema.sql и seed.sql и запускаются через SchemaInitializer. Flyway в основном варианте не используется. Если хотите Flyway, это отдельное изменение, его нужно делать после основной части.

CODEOWNERS:

~~~text
/pom.xml                                      @p1-lead
/src/main/java/ru/bridge360/http/             @p1-lead
/src/main/java/ru/bridge360/config/           @p1-lead
/src/main/java/ru/bridge360/db/               @p2-db
/src/main/resources/db/                       @p2-db
/src/main/java/ru/bridge360/api/VacancyHandler.java      @p3-vacancy
/src/main/java/ru/bridge360/api/CandidateHandler.java    @p3-vacancy
/src/main/java/ru/bridge360/api/MatchingHandler.java     @p4-matching
/src/main/java/ru/bridge360/api/ApplicationHandler.java  @p5-application
/src/main/java/ru/bridge360/api/RelocationHandler.java   @p5-application
/src/main/java/ru/bridge360/api/AnalyticsHandler.java    @p6-analytics
/src/test/java/ru/bridge360/support/          @p6-analytics
/docs/                                        @p6-analytics
~~~

Ветки и названия PR уже перечислены в разделе 2. Перед PR: git rebase main, mvn test, один approval.


## 4. Шаг 1. Каркас проекта

**Ветка:** `feature/00-project-skeleton`

**Исполнитель:** P1

**PR:** `[00] Project skeleton: Maven, HTTP server, config, health`

**Коммит:** `feat: add project skeleton and HTTP server`

Что делает шаг: Maven-проект, конфиг, HTTP-сервер, роутер, JSON, ошибки, health endpoint. Базы пока нет.


**Файл:** `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>ru.bridge360</groupId>
    <artifactId>bridge360</artifactId>
    <version>1.0.0</version>
    <name>Bridge360 hiring service</name>
    <description>Bridge360 hackathon backend on plain Java without Spring, Quarkus or Micronaut</description>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.release>17</maven.compiler.release>
    </properties>

    <dependencies>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.17.2</version>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.datatype</groupId>
            <artifactId>jackson-datatype-jsr310</artifactId>
            <version>2.17.2</version>
        </dependency>
        <dependency>
            <groupId>com.zaxxer</groupId>
            <artifactId>HikariCP</artifactId>
            <version>5.1.0</version>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <version>2.2.224</version>
        </dependency>
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>2.0.13</version>
        </dependency>
        <dependency>
            <groupId>ch.qos.logback</groupId>
            <artifactId>logback-classic</artifactId>
            <version>1.5.6</version>
        </dependency>

        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.3</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.assertj</groupId>
            <artifactId>assertj-core</artifactId>
            <version>3.26.0</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.5</version>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.6.0</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <createDependencyReducedPom>false</createDependencyReducedPom>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>ru.bridge360.App</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

**Файл:** `src/main/resources/config.properties`

```properties
server.port=8080
db.url=jdbc:h2:file:./data/bridge360;AUTO_SERVER=TRUE
db.user=sa
db.password=
cors.origin=*
```

**Файл:** `src/main/resources/logback.xml`

```xml
<configuration>
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} %-5level [%thread] %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    <root level="INFO">
        <appender-ref ref="STDOUT"/>
    </root>
</configuration>
```

**Файл:** `.gitignore`

```text
target/
data/
.idea/
*.iml
.DS_Store
.env
*.log
```

**Файл:** `.env.example`

```text
SERVER_PORT=8080
DB_URL=jdbc:h2:file:./data/bridge360;AUTO_SERVER=TRUE
DB_USER=sa
DB_PASSWORD=
CORS_ORIGIN=*
```

**Файл:** `src/main/java/ru/bridge360/config/AppConfig.java`

```java
package ru.bridge360.config;

import java.io.InputStream;
import java.util.Properties;

public record AppConfig(int port, String dbUrl, String dbUser, String dbPassword, String corsOrigin) {

    private static final String DEFAULT_DB_URL = "jdbc:h2:file:./data/bridge360;AUTO_SERVER=TRUE";

    public static AppConfig load() {
        Properties properties = new Properties();
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot load config.properties", exception);
        }
        int port = Integer.parseInt(env("SERVER_PORT", properties.getProperty("server.port", "8080")));
        String dbUrl = env("DB_URL", properties.getProperty("db.url", DEFAULT_DB_URL));
        String dbUser = env("DB_USER", properties.getProperty("db.user", "sa"));
        String dbPassword = env("DB_PASSWORD", properties.getProperty("db.password", ""));
        String corsOrigin = env("CORS_ORIGIN", properties.getProperty("cors.origin", "*"));
        return new AppConfig(port, dbUrl, dbUser, dbPassword, corsOrigin);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
```

**Файл:** `src/main/java/ru/bridge360/common/error/ApiException.java`

```java
package ru.bridge360.common.error;

public class ApiException extends RuntimeException {

    private final int status;
    private final String code;

    public ApiException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }
}
```

**Файл:** `src/main/java/ru/bridge360/common/error/BadRequestException.java`

```java
package ru.bridge360.common.error;

public class BadRequestException extends ApiException {

    public BadRequestException(String code, String message) {
        super(400, code, message);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/common/error/ForbiddenException.java`

```java
package ru.bridge360.common.error;

public class ForbiddenException extends ApiException {

    public ForbiddenException(String code, String message) {
        super(403, code, message);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/common/error/NotFoundException.java`

```java
package ru.bridge360.common.error;

public class NotFoundException extends ApiException {

    public NotFoundException(String code, String message) {
        super(404, code, message);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/common/error/ConflictException.java`

```java
package ru.bridge360.common.error;

public class ConflictException extends ApiException {

    public ConflictException(String code, String message) {
        super(409, code, message);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/common/error/ErrorResponse.java`

```java
package ru.bridge360.common.error;

public record ErrorResponse(String code, String message, Object details) {
}
```

**Файл:** `src/main/java/ru/bridge360/common/validation/Validator.java`

```java
package ru.bridge360.common.validation;

import ru.bridge360.common.error.BadRequestException;

import java.math.BigDecimal;

public final class Validator {

    private Validator() {
    }

    public static void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException("VALIDATION_ERROR", field + " must not be blank");
        }
    }

    public static void requireNonNegativeInt(Integer value, String field) {
        if (value == null || value < 0) {
            throw new BadRequestException("VALIDATION_ERROR", field + " must be an integer >= 0");
        }
    }

    public static void requirePositiveDecimal(BigDecimal value, String field) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("VALIDATION_ERROR", field + " must be greater than 0");
        }
    }

    public static void requireId(Long value, String field) {
        if (value == null || value <= 0) {
            throw new BadRequestException("VALIDATION_ERROR", field + " must be a positive number");
        }
    }

    public static long parseId(String value, String field) {
        try {
            long id = Long.parseLong(value);
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException exception) {
            throw new BadRequestException("VALIDATION_ERROR", field + " must be a positive number");
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/domain/Role.java`

```java
package ru.bridge360.domain;

public enum Role {
    RECRUITER,
    COMPANY
}
```

**Файл:** `src/main/java/ru/bridge360/http/Json.java`

```java
package ru.bridge360.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.bridge360.common.error.BadRequestException;

public final class Json {

    public static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private Json() {
    }

    public static String write(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot serialize JSON", exception);
        }
    }

    public static <T> T read(byte[] body, Class<T> type) {
        try {
            return MAPPER.readValue(body, type);
        } catch (Exception exception) {
            throw new BadRequestException("INVALID_JSON", "Invalid JSON body");
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/http/RequestContext.java`

```java
package ru.bridge360.http;

import com.sun.net.httpserver.Headers;
import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.domain.Role;

public record RequestContext(Role role, Long companyId) {

    public static RequestContext from(Headers headers) {
        String roleHeader = headers.getFirst("X-Role");
        if (roleHeader == null || roleHeader.isBlank()) {
            throw new BadRequestException("MISSING_ROLE", "X-Role header is required");
        }
        Role role;
        try {
            role = Role.valueOf(roleHeader.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("INVALID_ROLE", "X-Role must be recruiter or company");
        }
        Long companyId = null;
        if (role == Role.COMPANY) {
            String companyHeader = headers.getFirst("X-Company-Id");
            if (companyHeader == null || companyHeader.isBlank()) {
                throw new BadRequestException("MISSING_COMPANY", "X-Company-Id header is required for company role");
            }
            try {
                companyId = Long.parseLong(companyHeader.trim());
            } catch (NumberFormatException exception) {
                throw new BadRequestException("INVALID_COMPANY", "X-Company-Id must be a number");
            }
        }
        return new RequestContext(role, companyId);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/http/Request.java`

```java
package ru.bridge360.http;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class Request {

    private final String method;
    private final String path;
    private final Map<String, String> pathParams = new HashMap<>();
    private final Map<String, String> queryParams = new HashMap<>();
    private final Headers headers;
    private final byte[] body;

    private Request(String method, String path, Headers headers, byte[] body) {
        this.method = method;
        this.path = path;
        this.headers = headers;
        this.body = body;
    }

    public static Request from(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        byte[] body = exchange.getRequestBody().readAllBytes();
        Request request = new Request(exchange.getRequestMethod(), path, exchange.getRequestHeaders(), body);
        request.queryParams.putAll(parseQuery(exchange.getRequestURI().getRawQuery()));
        return request;
    }

    public String method() {
        return method;
    }

    public String path() {
        return path;
    }

    public String header(String name) {
        return headers.getFirst(name);
    }

    public String pathParam(String name) {
        return pathParams.get(name);
    }

    public String queryParam(String name) {
        return queryParams.get(name);
    }

    public byte[] body() {
        return body;
    }

    public <T> T body(Class<T> type) {
        return Json.read(body, type);
    }

    public RequestContext context() {
        return RequestContext.from(headers);
    }

    void setPathParams(Map<String, String> params) {
        pathParams.putAll(params);
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> result = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return result;
        }
        for (String pair : rawQuery.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            result.put(key, value);
        }
        return result;
    }
}
```

**Файл:** `src/main/java/ru/bridge360/http/Response.java`

```java
package ru.bridge360.http;

import java.nio.charset.StandardCharsets;

public record Response(int status, String contentType, byte[] body) {

    public static Response json(int status, Object value) {
        return new Response(status, "application/json", Json.write(value).getBytes(StandardCharsets.UTF_8));
    }

    public static Response text(int status, String value, String contentType) {
        return new Response(status, contentType, value.getBytes(StandardCharsets.UTF_8));
    }

    public static Response noContent() {
        return new Response(204, null, new byte[0]);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/http/Handler.java`

```java
package ru.bridge360.http;

@FunctionalInterface
public interface Handler {
    Response handle(Request request) throws Exception;
}
```

**Файл:** `src/main/java/ru/bridge360/http/Route.java`

```java
package ru.bridge360.http;

record Route(String method, String[] segments, Handler handler) {
}
```

**Файл:** `src/main/java/ru/bridge360/http/RouteMatch.java`

```java
package ru.bridge360.http;

import java.util.Map;

record RouteMatch(Route route, Map<String, String> params) {
}
```

**Файл:** `src/main/java/ru/bridge360/http/ErrorHandler.java`

```java
package ru.bridge360.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;
import ru.bridge360.common.error.ApiException;
import ru.bridge360.common.error.ErrorResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class ErrorHandler {

    private ErrorHandler() {
    }

    public static void write(HttpExchange exchange, Exception exception) throws IOException {
        int status;
        String code;
        String message;
        Object details = null;

        if (exception instanceof ApiException apiException) {
            status = apiException.status();
            code = apiException.code();
            message = apiException.getMessage();
        } else if (exception instanceof JsonProcessingException) {
            status = 400;
            code = "INVALID_JSON";
            message = "Invalid JSON body";
        } else {
            status = 500;
            code = "INTERNAL_ERROR";
            message = "Internal server error";
            exception.printStackTrace();
        }

        byte[] body = Json.write(new ErrorResponse(code, message, details)).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/http/Router.java`

```java
package ru.bridge360.http;

import com.sun.net.httpserver.HttpExchange;
import ru.bridge360.common.error.NotFoundException;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Router {

    private final Map<String, List<Route>> routes = new HashMap<>();
    private final String corsOrigin;

    public Router(String corsOrigin) {
        this.corsOrigin = corsOrigin;
    }

    public void add(String method, String pattern, Handler handler) {
        routes.computeIfAbsent(method.toUpperCase(), key -> new ArrayList<>())
                .add(new Route(method.toUpperCase(), split(pattern), handler));
    }

    public void handle(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        try {
            Request request = Request.from(exchange);
            RouteMatch match = find(request.method(), request.path());
            if (match == null) {
                throw new NotFoundException("NOT_FOUND", "Route not found: " + request.method() + " " + request.path());
            }
            request.setPathParams(match.params());
            Response response = match.route().handler().handle(request);
            write(exchange, response);
        } catch (Exception exception) {
            ErrorHandler.write(exchange, exception);
        }
    }

    private RouteMatch find(String method, String path) {
        List<Route> candidates = routes.getOrDefault(method.toUpperCase(), List.of());
        String[] actual = split(path);
        for (Route route : candidates) {
            if (route.segments().length != actual.length) {
                continue;
            }
            Map<String, String> params = new HashMap<>();
            boolean matched = true;
            for (int index = 0; index < actual.length; index++) {
                String pattern = route.segments()[index];
                if (pattern.startsWith("{") && pattern.endsWith("}")) {
                    params.put(pattern.substring(1, pattern.length() - 1), actual[index]);
                } else if (!pattern.equals(actual[index])) {
                    matched = false;
                    break;
                }
            }
            if (matched) {
                return new RouteMatch(route, params);
            }
        }
        return null;
    }

    private static String[] split(String path) {
        String normalized = path == null ? "" : path.trim();
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized.isEmpty() ? new String[0] : normalized.split("/");
    }

    private void write(HttpExchange exchange, Response response) throws IOException {
        if (response.contentType() != null) {
            exchange.getResponseHeaders().set("Content-Type", response.contentType());
        }
        addCors(exchange);
        if (response.status() == 204) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        exchange.sendResponseHeaders(response.status(), response.body().length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response.body());
        }
    }

    private void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", corsOrigin);
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PATCH,DELETE,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,X-Role,X-Company-Id");
    }
}
```

**Файл:** `src/main/java/ru/bridge360/http/HttpServerApp.java`

```java
package ru.bridge360.http;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public final class HttpServerApp {

    private final HttpServer server;

    public HttpServerApp(int port, Router router) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.createContext("/", router::handle);
        this.server.setExecutor(Executors.newFixedThreadPool(16));
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    public int port() {
        return server.getAddress().getPort();
    }
}
```

**Файл:** `src/main/java/ru/bridge360/App.java` (версия шага 1)

```java
package ru.bridge360;

import ru.bridge360.config.AppConfig;
import ru.bridge360.http.HttpServerApp;
import ru.bridge360.http.Response;
import ru.bridge360.http.Router;

import java.util.Map;

public final class App {

    private App() {
    }

    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load();
        Router router = new Router(config.corsOrigin());
        router.add("GET", "/health", request -> Response.json(200, Map.of("status", "ok")));

        HttpServerApp server = new HttpServerApp(config.port(), router);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        System.out.println("Bridge360 started on http://localhost:" + server.port());
        Thread.currentThread().join();
    }
}
```

Проверка:

```bash
mvn test
mvn -q -DskipTests package
java -jar target/bridge360-1.0.0.jar
curl http://localhost:8080/health
```

Ожидаемо: `{"status":"ok"}`.

## 5. Шаг 2. База данных и транзакции

**Ветка:** `feature/01-db-schema`

**Исполнитель:** P1 + P2

**PR:** `[01] Database schema, H2, transactions and seed companies`

**Коммит:** `feat: add database schema and transaction infrastructure`

Что делает шаг: H2 file, схема, seed компаний C1/C2, `DataSource`, `TransactionTemplate`, `AppContext`, пустые модули. `App.java` становится финальным и больше не меняется.


**Файл:** `src/main/java/ru/bridge360/config/DataSourceFactory.java`

```java
package ru.bridge360.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class DataSourceFactory {

    private DataSourceFactory() {
    }

    public static HikariDataSource create(AppConfig config) {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.dbUrl());
        hikariConfig.setUsername(config.dbUser());
        hikariConfig.setPassword(config.dbPassword());
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setMinimumIdle(1);
        hikariConfig.setPoolName("bridge360-pool");
        return new HikariDataSource(hikariConfig);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/db/DataAccessException.java`

```java
package ru.bridge360.db;

public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/db/SqlFunction.java`

```java
package ru.bridge360.db;

import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
public interface SqlFunction<T> {
    T apply(Connection connection) throws SQLException;
}
```

**Файл:** `src/main/java/ru/bridge360/db/TransactionTemplate.java`

```java
package ru.bridge360.db;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class TransactionTemplate {

    private final DataSource dataSource;

    public TransactionTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> T inTransaction(SqlFunction<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                T result = work.apply(connection);
                connection.commit();
                return result;
            } catch (SQLException exception) {
                connection.rollback();
                throw new DataAccessException("Transaction failed", exception);
            } catch (RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot open transaction", exception);
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/db/SchemaInitializer.java`

```java
package ru.bridge360.db;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SchemaInitializer {

    private SchemaInitializer() {
    }

    public static void initialize(DataSource dataSource) {
        run(dataSource, "db/schema.sql");
        run(dataSource, "db/seed.sql");
    }

    private static void run(DataSource dataSource, String resource) {
        String script = read(resource);
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            for (String part : script.split(";")) {
                String sql = part.trim();
                if (!sql.isEmpty()) {
                    statement.execute(sql);
                }
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot execute " + resource, exception);
        }
    }

    private static String read(String resource) {
        try (InputStream input = SchemaInitializer.class.getClassLoader().getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException("Resource not found: " + resource);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read " + resource, exception);
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/http/AppContext.java`

```java
package ru.bridge360.http;

import ru.bridge360.config.AppConfig;
import ru.bridge360.db.TransactionTemplate;

import javax.sql.DataSource;

public record AppContext(DataSource dataSource, TransactionTemplate transactionTemplate, AppConfig config) {
}
```

**Файл:** `src/main/resources/db/schema.sql`

```sql
CREATE TABLE IF NOT EXISTS companies (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS vacancies (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    specialization VARCHAR(255) NOT NULL,
    min_experience_years INT NOT NULL,
    salary_budget_max DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_vacancies_company FOREIGN KEY (company_id) REFERENCES companies(id),
    CONSTRAINT chk_vacancies_experience CHECK (min_experience_years >= 0),
    CONSTRAINT chk_vacancies_salary CHECK (salary_budget_max > 0),
    CONSTRAINT chk_vacancies_status CHECK (status IN ('open', 'closed'))
);

CREATE INDEX IF NOT EXISTS idx_vacancies_company ON vacancies(company_id);
CREATE INDEX IF NOT EXISTS idx_vacancies_status ON vacancies(status);

CREATE TABLE IF NOT EXISTS candidates (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    specialization VARCHAR(255) NOT NULL,
    experience_years INT NOT NULL,
    salary_expectation DECIMAL(15,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT chk_candidates_experience CHECK (experience_years >= 0),
    CONSTRAINT chk_candidates_salary CHECK (salary_expectation > 0)
);

CREATE TABLE IF NOT EXISTS applications (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    vacancy_id BIGINT NOT NULL,
    candidate_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_applications_vacancy FOREIGN KEY (vacancy_id) REFERENCES vacancies(id),
    CONSTRAINT fk_applications_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id),
    CONSTRAINT uk_applications_pair UNIQUE (vacancy_id, candidate_id),
    CONSTRAINT chk_applications_status CHECK (status IN ('proposed', 'accepted', 'rejected', 'offer_confirmed', 'started'))
);

CREATE INDEX IF NOT EXISTS idx_applications_vacancy ON applications(vacancy_id);
CREATE INDEX IF NOT EXISTS idx_applications_candidate ON applications(candidate_id);
CREATE INDEX IF NOT EXISTS idx_applications_status ON applications(status);

CREATE TABLE IF NOT EXISTS application_history (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    application_id BIGINT NOT NULL,
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    role VARCHAR(20) NOT NULL,
    reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_history_application FOREIGN KEY (application_id) REFERENCES applications(id)
);

CREATE INDEX IF NOT EXISTS idx_history_application ON application_history(application_id, created_at);

CREATE TABLE IF NOT EXISTS relocation_items (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    application_id BIGINT NOT NULL,
    item_name VARCHAR(255) NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at TIMESTAMP,
    CONSTRAINT fk_relocation_application FOREIGN KEY (application_id) REFERENCES applications(id),
    CONSTRAINT uk_relocation_item UNIQUE (application_id, item_name)
);

CREATE INDEX IF NOT EXISTS idx_relocation_application ON relocation_items(application_id);
```

**Файл:** `src/main/resources/db/seed.sql`

```sql
MERGE INTO companies (id, name) KEY(id) VALUES (1, 'Компания Альфа');
MERGE INTO companies (id, name) KEY(id) VALUES (2, 'Компания Бета');
ALTER TABLE companies ALTER COLUMN id RESTART WITH 3;
```

**Файл:** `src/main/java/ru/bridge360/module/Module.java`

```java
package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public interface Module {
    void register(Router router, AppContext context);
}
```

**Файл:** `src/main/java/ru/bridge360/App.java`

```java
package ru.bridge360;

import com.zaxxer.hikari.HikariDataSource;
import ru.bridge360.config.AppConfig;
import ru.bridge360.config.DataSourceFactory;
import ru.bridge360.db.SchemaInitializer;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.HttpServerApp;
import ru.bridge360.http.Response;
import ru.bridge360.http.Router;
import ru.bridge360.module.AnalyticsModule;
import ru.bridge360.module.ApplicationModule;
import ru.bridge360.module.CandidateModule;
import ru.bridge360.module.MatchingModule;
import ru.bridge360.module.Module;
import ru.bridge360.module.RelocationModule;
import ru.bridge360.module.VacancyModule;

import java.util.List;
import java.util.Map;

public final class App {

    private App() {
    }

    public static void main(String[] args) throws Exception {
        AppConfig config = AppConfig.load();
        HikariDataSource dataSource = DataSourceFactory.create(config);
        try {
            SchemaInitializer.initialize(dataSource);
            AppContext context = new AppContext(dataSource, new TransactionTemplate(dataSource), config);
            Router router = new Router(config.corsOrigin());
            router.add("GET", "/health", request -> Response.json(200, Map.of("status", "ok")));

            List<Module> modules = List.of(
                    new VacancyModule(),
                    new CandidateModule(),
                    new MatchingModule(),
                    new ApplicationModule(),
                    new RelocationModule(),
                    new AnalyticsModule());
            modules.forEach(module -> module.register(router, context));

            HttpServerApp server = new HttpServerApp(config.port(), router);
            server.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                server.stop();
                dataSource.close();
            }));

            System.out.println("Bridge360 started on http://localhost:" + server.port());
            Thread.currentThread().join();
        } catch (Exception exception) {
            dataSource.close();
            throw exception;
        }
    }
}
```

**Пустые модули шага 2.** Создайте шесть файлов с одинаковой структурой. В следующем шаге нужные модули будут заменены реальной реализацией.

**Файл:** `src/main/java/ru/bridge360/module/VacancyModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public final class VacancyModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        // routes will be added in the next step
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/CandidateModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public final class CandidateModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        // routes will be added in the next step
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/MatchingModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public final class MatchingModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        // routes will be added in the next step
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/ApplicationModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public final class ApplicationModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        // routes will be added in the next step
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/RelocationModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public final class RelocationModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        // routes will be added in the next step
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/AnalyticsModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public final class AnalyticsModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        // routes will be added in the next step
    }
}
```

Проверка:

```bash
mvn test
rm -rf data
mvn -q -DskipTests package
java -jar target/bridge360-1.0.0.jar
curl http://localhost:8080/health
```

После старта появится `data/bridge360.mv.db`, в базе будут компании 1 и 2.

## 6. Шаг 3. Вакансии и кандидаты

**Ветка:** `feature/02-vacancy-candidate`

**Исполнитель:** P3

**PR:** `[02] Vacancy and candidate CRUD with access control`

**Коммит:** `feat: add vacancy and candidate CRUD`

Что делает шаг: доменные записи, DTO, репозитории, сервисы и обработчики для вакансий и кандидатов. Здесь же появляется `ApplicationRepository`, потому что закрытие вакансии и видимость кандидата уже зависят от кандидатур.


**Файл:** `src/main/java/ru/bridge360/domain/Company.java`

```java
package ru.bridge360.domain;

public record Company(long id, String name) {
}
```

**Файл:** `src/main/java/ru/bridge360/domain/Vacancy.java`

```java
package ru.bridge360.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Vacancy(
        long id,
        long companyId,
        String title,
        String specialization,
        int minExperienceYears,
        BigDecimal salaryBudgetMax,
        VacancyStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public Vacancy withId(long newId) {
        return new Vacancy(newId, companyId, title, specialization, minExperienceYears, salaryBudgetMax, status, createdAt, updatedAt);
    }

    public Vacancy withStatus(VacancyStatus newStatus) {
        return new Vacancy(id, companyId, title, specialization, minExperienceYears, salaryBudgetMax, newStatus, createdAt, updatedAt);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/domain/VacancyStatus.java`

```java
package ru.bridge360.domain;

public enum VacancyStatus {
    OPEN,
    CLOSED;

    public String dbValue() {
        return name().toLowerCase();
    }

    public static VacancyStatus fromDb(String value) {
        return valueOf(value.toUpperCase());
    }
}
```

**Файл:** `src/main/java/ru/bridge360/domain/Candidate.java`

```java
package ru.bridge360.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Candidate(
        long id,
        String name,
        String specialization,
        int experienceYears,
        BigDecimal salaryExpectation,
        Instant createdAt) {

    public Candidate withId(long newId) {
        return new Candidate(newId, name, specialization, experienceYears, salaryExpectation, createdAt);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/domain/Application.java`

```java
package ru.bridge360.domain;

import java.time.Instant;

public record Application(
        long id,
        long vacancyId,
        long candidateId,
        ApplicationStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public Application withId(long newId) {
        return new Application(newId, vacancyId, candidateId, status, createdAt, updatedAt);
    }

    public Application withStatus(ApplicationStatus newStatus) {
        return new Application(id, vacancyId, candidateId, newStatus, createdAt, updatedAt);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/domain/ApplicationStatus.java`

```java
package ru.bridge360.domain;

public enum ApplicationStatus {
    PROPOSED,
    ACCEPTED,
    REJECTED,
    OFFER_CONFIRMED,
    STARTED;

    public boolean canTransitionTo(ApplicationStatus target) {
        return switch (this) {
            case PROPOSED -> target == ACCEPTED || target == REJECTED;
            case ACCEPTED -> target == OFFER_CONFIRMED;
            case OFFER_CONFIRMED -> target == STARTED;
            case REJECTED, STARTED -> false;
        };
    }

    public String dbValue() {
        return name().toLowerCase();
    }

    public static ApplicationStatus fromDb(String value) {
        return valueOf(value.toUpperCase());
    }
}
```

**Файл:** `src/main/java/ru/bridge360/dto/VacancyDtos.java`

```java
package ru.bridge360.dto;

import ru.bridge360.domain.Vacancy;

import java.math.BigDecimal;

public final class VacancyDtos {

    private VacancyDtos() {
    }

    public record CreateVacancyRequest(
            String title,
            String specialization,
            Integer minExperienceYears,
            BigDecimal salaryBudgetMax) {
    }

    public record VacancyResponse(
            long id,
            long companyId,
            String title,
            String specialization,
            int minExperienceYears,
            BigDecimal salaryBudgetMax,
            String status) {

        public static VacancyResponse from(Vacancy vacancy) {
            return new VacancyResponse(
                    vacancy.id(),
                    vacancy.companyId(),
                    vacancy.title(),
                    vacancy.specialization(),
                    vacancy.minExperienceYears(),
                    vacancy.salaryBudgetMax(),
                    vacancy.status().dbValue());
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/dto/CandidateDtos.java`

```java
package ru.bridge360.dto;

import ru.bridge360.domain.Candidate;

import java.math.BigDecimal;

public final class CandidateDtos {

    private CandidateDtos() {
    }

    public record CreateCandidateRequest(
            String name,
            String specialization,
            Integer experienceYears,
            BigDecimal salaryExpectation) {
    }

    public record CandidateResponse(
            long id,
            String name,
            String specialization,
            int experienceYears,
            BigDecimal salaryExpectation) {

        public static CandidateResponse from(Candidate candidate) {
            return new CandidateResponse(
                    candidate.id(),
                    candidate.name(),
                    candidate.specialization(),
                    candidate.experienceYears(),
                    candidate.salaryExpectation());
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/repository/CompanyRepository.java`

```java
package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.Company;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public final class CompanyRepository {

    private final DataSource dataSource;

    public CompanyRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Optional<Company> findById(long id) {
        try (Connection connection = dataSource.getConnection()) {
            return findById(connection, id);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find company", exception);
        }
    }

    public Optional<Company> findById(Connection connection, long id) throws SQLException {
        String sql = "SELECT id, name FROM companies WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public boolean existsById(long id) {
        return findById(id).isPresent();
    }

    public Optional<Company> findByName(String name) {
        String sql = "SELECT id, name FROM companies WHERE name = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find company by name", exception);
        }
    }

    private Company map(ResultSet resultSet) throws SQLException {
        return new Company(resultSet.getLong("id"), resultSet.getString("name"));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/repository/VacancyRepository.java`

```java
package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class VacancyRepository {

    private final DataSource dataSource;

    public VacancyRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Vacancy insert(Connection connection, Vacancy vacancy) throws SQLException {
        String sql = """
                INSERT INTO vacancies
                    (company_id, title, specialization, min_experience_years, salary_budget_max, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, vacancy.companyId());
            statement.setString(2, vacancy.title());
            statement.setString(3, vacancy.specialization());
            statement.setInt(4, vacancy.minExperienceYears());
            statement.setBigDecimal(5, vacancy.salaryBudgetMax());
            statement.setString(6, vacancy.status().dbValue());
            statement.setTimestamp(7, Timestamp.from(vacancy.createdAt()));
            statement.setTimestamp(8, Timestamp.from(vacancy.updatedAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated id for vacancy");
                }
                return vacancy.withId(keys.getLong(1));
            }
        }
    }

    public Optional<Vacancy> findById(long id) {
        try (Connection connection = dataSource.getConnection()) {
            return findById(connection, id);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find vacancy", exception);
        }
    }

    public Optional<Vacancy> findById(Connection connection, long id) throws SQLException {
        return find(connection, id, false);
    }

    public Optional<Vacancy> findByIdForUpdate(Connection connection, long id) throws SQLException {
        return find(connection, id, true);
    }

    private Optional<Vacancy> find(Connection connection, long id, boolean forUpdate) throws SQLException {
        String sql = "SELECT * FROM vacancies WHERE id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public List<Vacancy> findAll() {
        String sql = "SELECT * FROM vacancies ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Vacancy> result = new ArrayList<>();
            while (resultSet.next()) {
                result.add(map(resultSet));
            }
            return result;
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot list vacancies", exception);
        }
    }

    public List<Vacancy> findByCompanyId(long companyId) {
        String sql = "SELECT * FROM vacancies WHERE company_id = ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, companyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Vacancy> result = new ArrayList<>();
                while (resultSet.next()) {
                    result.add(map(resultSet));
                }
                return result;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot list company vacancies", exception);
        }
    }

    public void updateStatus(Connection connection, long id, VacancyStatus status) throws SQLException {
        String sql = "UPDATE vacancies SET status = ?, updated_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            statement.setTimestamp(2, Timestamp.from(java.time.Instant.now()));
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    public long countByStatus(VacancyStatus status) {
        String sql = "SELECT COUNT(*) FROM vacancies WHERE status = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot count vacancies", exception);
        }
    }

    public long countByStatusAndCompany(VacancyStatus status, long companyId) {
        String sql = "SELECT COUNT(*) FROM vacancies WHERE status = ? AND company_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            statement.setLong(2, companyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot count company vacancies", exception);
        }
    }

    private Vacancy map(ResultSet resultSet) throws SQLException {
        return new Vacancy(
                resultSet.getLong("id"),
                resultSet.getLong("company_id"),
                resultSet.getString("title"),
                resultSet.getString("specialization"),
                resultSet.getInt("min_experience_years"),
                resultSet.getBigDecimal("salary_budget_max"),
                VacancyStatus.fromDb(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toInstant(),
                resultSet.getTimestamp("updated_at").toInstant());
    }
}
```

**Файл:** `src/main/java/ru/bridge360/repository/CandidateRepository.java`

```java
package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.Candidate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class CandidateRepository {

    private final DataSource dataSource;

    public CandidateRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Candidate insert(Connection connection, Candidate candidate) throws SQLException {
        String sql = """
                INSERT INTO candidates (name, specialization, experience_years, salary_expectation, created_at)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, candidate.name());
            statement.setString(2, candidate.specialization());
            statement.setInt(3, candidate.experienceYears());
            statement.setBigDecimal(4, candidate.salaryExpectation());
            statement.setTimestamp(5, Timestamp.from(candidate.createdAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated id for candidate");
                }
                return candidate.withId(keys.getLong(1));
            }
        }
    }

    public Optional<Candidate> findById(long id) {
        try (Connection connection = dataSource.getConnection()) {
            return findById(connection, id);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find candidate", exception);
        }
    }

    public Optional<Candidate> findById(Connection connection, long id) throws SQLException {
        String sql = "SELECT * FROM candidates WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public List<Candidate> findAll() {
        String sql = "SELECT * FROM candidates ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Candidate> result = new ArrayList<>();
            while (resultSet.next()) {
                result.add(map(resultSet));
            }
            return result;
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot list candidates", exception);
        }
    }

    private Candidate map(ResultSet resultSet) throws SQLException {
        return new Candidate(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getString("specialization"),
                resultSet.getInt("experience_years"),
                resultSet.getBigDecimal("salary_expectation"),
                resultSet.getTimestamp("created_at").toInstant());
    }
}
```

**Файл:** `src/main/java/ru/bridge360/repository/ApplicationRepository.java`

```java
package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.Application;
import ru.bridge360.domain.ApplicationStatus;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ApplicationRepository {

    private final DataSource dataSource;

    public ApplicationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Application insert(Connection connection, Application application) throws SQLException {
        String sql = """
                INSERT INTO applications (vacancy_id, candidate_id, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, application.vacancyId());
            statement.setLong(2, application.candidateId());
            statement.setString(3, application.status().dbValue());
            statement.setTimestamp(4, Timestamp.from(application.createdAt()));
            statement.setTimestamp(5, Timestamp.from(application.updatedAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated id for application");
                }
                return application.withId(keys.getLong(1));
            }
        }
    }

    public Optional<Application> findById(long id) {
        try (Connection connection = dataSource.getConnection()) {
            return findById(connection, id);
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot find application", exception);
        }
    }

    public Optional<Application> findById(Connection connection, long id) throws SQLException {
        return find(connection, id, false);
    }

    public Optional<Application> findByIdForUpdate(Connection connection, long id) throws SQLException {
        return find(connection, id, true);
    }

    private Optional<Application> find(Connection connection, long id, boolean forUpdate) throws SQLException {
        String sql = "SELECT * FROM applications WHERE id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public Optional<Application> findByVacancyAndCandidate(Connection connection, long vacancyId, long candidateId) throws SQLException {
        String sql = "SELECT * FROM applications WHERE vacancy_id = ? AND candidate_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vacancyId);
            statement.setLong(2, candidateId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public boolean existsByVacancyAndCandidate(Connection connection, long vacancyId, long candidateId) throws SQLException {
        return findByVacancyAndCandidate(connection, vacancyId, candidateId).isPresent();
    }

    public void updateStatus(Connection connection, long id, ApplicationStatus status, Instant updatedAt) throws SQLException {
        String sql = "UPDATE applications SET status = ?, updated_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            statement.setTimestamp(2, Timestamp.from(updatedAt));
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    public List<ApplicationCandidateRow> findByVacancyIdWithCandidate(long vacancyId) {
        String sql = """
                SELECT a.id AS application_id, c.id AS candidate_id, c.name, c.specialization,
                       c.experience_years, c.salary_expectation, a.status
                FROM applications a
                JOIN candidates c ON c.id = a.candidate_id
                WHERE a.vacancy_id = ?
                ORDER BY a.id
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vacancyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ApplicationCandidateRow> result = new ArrayList<>();
                while (resultSet.next()) {
                    result.add(new ApplicationCandidateRow(
                            resultSet.getLong("application_id"),
                            resultSet.getLong("candidate_id"),
                            resultSet.getString("name"),
                            resultSet.getString("specialization"),
                            resultSet.getInt("experience_years"),
                            resultSet.getBigDecimal("salary_expectation"),
                            resultSet.getString("status")));
                }
                return result;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot list applications", exception);
        }
    }

    public long countByVacancyIdAndStatus(Connection connection, long vacancyId, ApplicationStatus status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM applications WHERE vacancy_id = ? AND status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, vacancyId);
            statement.setString(2, status.dbValue());
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1);
            }
        }
    }

    public boolean existsByCandidateIdAndCompanyId(long candidateId, long companyId) {
        String sql = """
                SELECT 1
                FROM applications a
                JOIN vacancies v ON v.id = a.vacancy_id
                WHERE a.candidate_id = ? AND v.company_id = ?
                LIMIT 1
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, candidateId);
            statement.setLong(2, companyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot check candidate visibility", exception);
        }
    }

    public long countByStatus(ApplicationStatus status) {
        String sql = "SELECT COUNT(*) FROM applications WHERE status = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot count applications", exception);
        }
    }

    public long countByStatusAndCompany(ApplicationStatus status, long companyId) {
        String sql = """
                SELECT COUNT(*)
                FROM applications a
                JOIN vacancies v ON v.id = a.vacancy_id
                WHERE a.status = ? AND v.company_id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.dbValue());
            statement.setLong(2, companyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1);
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot count company applications", exception);
        }
    }

    private Application map(ResultSet resultSet) throws SQLException {
        return new Application(
                resultSet.getLong("id"),
                resultSet.getLong("vacancy_id"),
                resultSet.getLong("candidate_id"),
                ApplicationStatus.fromDb(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toInstant(),
                resultSet.getTimestamp("updated_at").toInstant());
    }

    public record ApplicationCandidateRow(
            long applicationId,
            long candidateId,
            String candidateName,
            String specialization,
            int experienceYears,
            BigDecimal salaryExpectation,
            String status) {
    }
}
```

**Файл:** `src/main/java/ru/bridge360/service/AccessGuard.java`

```java
package ru.bridge360.service;

import ru.bridge360.common.error.ForbiddenException;
import ru.bridge360.domain.Role;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.http.RequestContext;

public final class AccessGuard {

    private AccessGuard() {
    }

    public static void requireRecruiter(RequestContext context) {
        if (context.role() != Role.RECRUITER) {
            throw new ForbiddenException("FORBIDDEN", "Recruiter role required");
        }
    }

    public static void requireCompany(RequestContext context) {
        if (context.role() != Role.COMPANY) {
            throw new ForbiddenException("FORBIDDEN", "Company role required");
        }
    }

    public static void requireCompanyOwns(RequestContext context, Vacancy vacancy) {
        requireCompany(context);
        if (vacancy.companyId() != context.companyId()) {
            throw new ForbiddenException("FORBIDDEN", "Vacancy belongs to another company");
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/service/VacancyService.java`

```java
package ru.bridge360.service;

import ru.bridge360.common.error.ConflictException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.common.validation.Validator;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.ApplicationStatus;
import ru.bridge360.domain.Role;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.dto.VacancyDtos.CreateVacancyRequest;
import ru.bridge360.dto.VacancyDtos.VacancyResponse;
import ru.bridge360.http.RequestContext;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CompanyRepository;
import ru.bridge360.repository.VacancyRepository;

import java.time.Instant;
import java.util.List;

public final class VacancyService {

    private final VacancyRepository vacancyRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;
    private final TransactionTemplate transactionTemplate;

    public VacancyService(
            VacancyRepository vacancyRepository,
            CompanyRepository companyRepository,
            ApplicationRepository applicationRepository,
            TransactionTemplate transactionTemplate) {
        this.vacancyRepository = vacancyRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public VacancyResponse create(RequestContext context, CreateVacancyRequest request) {
        AccessGuard.requireCompany(context);
        Validator.requireNotBlank(request.title(), "title");
        Validator.requireNotBlank(request.specialization(), "specialization");
        Validator.requireNonNegativeInt(request.minExperienceYears(), "minExperienceYears");
        Validator.requirePositiveDecimal(request.salaryBudgetMax(), "salaryBudgetMax");
        if (!companyRepository.existsById(context.companyId())) {
            throw new NotFoundException("COMPANY_NOT_FOUND", "Company not found");
        }
        return transactionTemplate.inTransaction(connection -> {
            Instant now = Instant.now();
            Vacancy vacancy = new Vacancy(
                    0,
                    context.companyId(),
                    request.title().trim(),
                    request.specialization().trim(),
                    request.minExperienceYears(),
                    request.salaryBudgetMax(),
                    VacancyStatus.OPEN,
                    now,
                    now);
            return VacancyResponse.from(vacancyRepository.insert(connection, vacancy));
        });
    }

    public List<VacancyResponse> list(RequestContext context) {
        List<Vacancy> vacancies = context.role() == Role.COMPANY
                ? vacancyRepository.findByCompanyId(context.companyId())
                : vacancyRepository.findAll();
        return vacancies.stream().map(VacancyResponse::from).toList();
    }

    public VacancyResponse get(RequestContext context, long id) {
        Vacancy vacancy = vacancyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("VACANCY_NOT_FOUND", "Vacancy not found"));
        if (context.role() == Role.COMPANY && vacancy.companyId() != context.companyId()) {
            throw new ru.bridge360.common.error.ForbiddenException("FORBIDDEN", "Vacancy belongs to another company");
        }
        return VacancyResponse.from(vacancy);
    }

    public VacancyResponse close(RequestContext context, long id) {
        AccessGuard.requireRecruiter(context);
        return transactionTemplate.inTransaction(connection -> {
            Vacancy vacancy = vacancyRepository.findByIdForUpdate(connection, id)
                    .orElseThrow(() -> new NotFoundException("VACANCY_NOT_FOUND", "Vacancy not found"));
            if (vacancy.status() == VacancyStatus.CLOSED) {
                throw new ConflictException("VACANCY_CLOSED", "Vacancy is already closed");
            }
            long started = applicationRepository.countByVacancyIdAndStatus(connection, id, ApplicationStatus.STARTED);
            if (started == 0) {
                throw new ConflictException("NO_STARTED_APPLICATION", "Vacancy cannot be closed without a started application");
            }
            vacancyRepository.updateStatus(connection, id, VacancyStatus.CLOSED);
            return VacancyResponse.from(vacancy.withStatus(VacancyStatus.CLOSED));
        });
    }
}
```

**Файл:** `src/main/java/ru/bridge360/service/CandidateService.java`

```java
package ru.bridge360.service;

import ru.bridge360.common.error.ForbiddenException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.common.validation.Validator;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.Candidate;
import ru.bridge360.domain.Role;
import ru.bridge360.dto.CandidateDtos.CandidateResponse;
import ru.bridge360.dto.CandidateDtos.CreateCandidateRequest;
import ru.bridge360.http.RequestContext;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CandidateRepository;

import java.time.Instant;

public final class CandidateService {

    private final CandidateRepository candidateRepository;
    private final ApplicationRepository applicationRepository;
    private final TransactionTemplate transactionTemplate;

    public CandidateService(
            CandidateRepository candidateRepository,
            ApplicationRepository applicationRepository,
            TransactionTemplate transactionTemplate) {
        this.candidateRepository = candidateRepository;
        this.applicationRepository = applicationRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public CandidateResponse create(RequestContext context, CreateCandidateRequest request) {
        AccessGuard.requireRecruiter(context);
        Validator.requireNotBlank(request.name(), "name");
        Validator.requireNotBlank(request.specialization(), "specialization");
        Validator.requireNonNegativeInt(request.experienceYears(), "experienceYears");
        Validator.requirePositiveDecimal(request.salaryExpectation(), "salaryExpectation");
        return transactionTemplate.inTransaction(connection -> {
            Candidate candidate = new Candidate(
                    0,
                    request.name().trim(),
                    request.specialization().trim(),
                    request.experienceYears(),
                    request.salaryExpectation(),
                    Instant.now());
            return CandidateResponse.from(candidateRepository.insert(connection, candidate));
        });
    }

    public CandidateResponse get(RequestContext context, long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("CANDIDATE_NOT_FOUND", "Candidate not found"));
        if (context.role() == Role.COMPANY
                && !applicationRepository.existsByCandidateIdAndCompanyId(id, context.companyId())) {
            throw new ForbiddenException("FORBIDDEN", "Candidate was not proposed to this company");
        }
        return CandidateResponse.from(candidate);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/api/VacancyHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.dto.VacancyDtos.CreateVacancyRequest;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.VacancyService;

public final class VacancyHandler {

    private final VacancyService vacancyService;

    public VacancyHandler(VacancyService vacancyService) {
        this.vacancyService = vacancyService;
    }

    public Response create(Request request) {
        return Response.json(201, vacancyService.create(request.context(), request.body(CreateVacancyRequest.class)));
    }

    public Response list(Request request) {
        return Response.json(200, vacancyService.list(request.context()));
    }

    public Response get(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        return Response.json(200, vacancyService.get(request.context(), id));
    }

    public Response close(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        return Response.json(200, vacancyService.close(request.context(), id));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/api/CandidateHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.dto.CandidateDtos.CreateCandidateRequest;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.CandidateService;

public final class CandidateHandler {

    private final CandidateService candidateService;

    public CandidateHandler(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    public Response create(Request request) {
        return Response.json(201, candidateService.create(request.context(), request.body(CreateCandidateRequest.class)));
    }

    public Response get(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "id");
        return Response.json(200, candidateService.get(request.context(), id));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/VacancyModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.VacancyHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CompanyRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.VacancyService;

public final class VacancyModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        VacancyRepository vacancyRepository = new VacancyRepository(context.dataSource());
        CompanyRepository companyRepository = new CompanyRepository(context.dataSource());
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        VacancyService service = new VacancyService(
                vacancyRepository,
                companyRepository,
                applicationRepository,
                context.transactionTemplate());
        VacancyHandler handler = new VacancyHandler(service);

        router.add("POST", "/api/vacancies", handler::create);
        router.add("GET", "/api/vacancies", handler::list);
        router.add("GET", "/api/vacancies/{id}", handler::get);
        router.add("POST", "/api/vacancies/{id}/close", handler::close);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/CandidateModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.CandidateHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.service.CandidateService;

public final class CandidateModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        CandidateRepository candidateRepository = new CandidateRepository(context.dataSource());
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        CandidateService service = new CandidateService(
                candidateRepository,
                applicationRepository,
                context.transactionTemplate());
        CandidateHandler handler = new CandidateHandler(service);

        router.add("POST", "/api/candidates", handler::create);
        router.add("GET", "/api/candidates/{id}", handler::get);
    }
}
```

Проверка:

```bash
mvn test
rm -rf data
mvn -q -DskipTests package
java -jar target/bridge360-1.0.0.jar
```

```bash
curl -X POST http://localhost:8080/api/vacancies \
  -H 'Content-Type: application/json' \
  -H 'X-Role: company' \
  -H 'X-Company-Id: 1' \
  -d '{"title":"Java-разработчик","specialization":"Java","minExperienceYears":3,"salaryBudgetMax":200000}'

curl -X POST http://localhost:8080/api/candidates \
  -H 'Content-Type: application/json' \
  -H 'X-Role: recruiter' \
  -d '{"name":"Иван","specialization":"Java","experienceYears":4,"salaryExpectation":180000}'
```

Ожидаемо: вакансия и кандидат созданы, у обоих есть ID, компания 2 не видит вакансию компании 1.

## 7. Шаг 4. Matching

**Ветка:** `feature/03-matching`

**Исполнитель:** P4

**PR:** `[03] Matching by specialization, experience and salary`

**Коммит:** `feat: add candidate matching`

Что делает шаг: оценка 0-3 по трём критериям, объяснение по каждому критерию, сортировка по убыванию балла и по возрастанию `candidate_id` при равенстве.


**Файл:** `src/main/java/ru/bridge360/dto/MatchingDtos.java`

```java
package ru.bridge360.dto;

import java.math.BigDecimal;
import java.util.List;

public final class MatchingDtos {

    private MatchingDtos() {
    }

    public record CriterionResponse(String name, boolean passed, String explanation) {
    }

    public record MatchResponse(
            long candidateId,
            String name,
            String specialization,
            int experienceYears,
            BigDecimal salaryExpectation,
            int score,
            List<CriterionResponse> criteria) {
    }
}
```

**Файл:** `src/main/java/ru/bridge360/service/MatchingService.java`

```java
package ru.bridge360.service;

import ru.bridge360.common.error.ConflictException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.domain.Candidate;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.dto.MatchingDtos.CriterionResponse;
import ru.bridge360.dto.MatchingDtos.MatchResponse;
import ru.bridge360.http.RequestContext;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.repository.VacancyRepository;

import java.util.Comparator;
import java.util.List;

public final class MatchingService {

    private final VacancyRepository vacancyRepository;
    private final CandidateRepository candidateRepository;

    public MatchingService(VacancyRepository vacancyRepository, CandidateRepository candidateRepository) {
        this.vacancyRepository = vacancyRepository;
        this.candidateRepository = candidateRepository;
    }

    public List<MatchResponse> listMatches(RequestContext context, long vacancyId) {
        AccessGuard.requireRecruiter(context);
        Vacancy vacancy = vacancyRepository.findById(vacancyId)
                .orElseThrow(() -> new NotFoundException("VACANCY_NOT_FOUND", "Vacancy not found"));
        if (vacancy.status() != VacancyStatus.OPEN) {
            throw new ConflictException("VACANCY_CLOSED", "Vacancy is closed");
        }
        return candidateRepository.findAll().stream()
                .map(candidate -> evaluate(vacancy, candidate))
                .sorted(Comparator.comparingInt(MatchResponse::score).reversed()
                        .thenComparingLong(MatchResponse::candidateId))
                .toList();
    }

    public static MatchResponse evaluate(Vacancy vacancy, Candidate candidate) {
        boolean specializationMatches = vacancy.specialization().trim()
                .equalsIgnoreCase(candidate.specialization().trim());
        boolean experienceMatches = candidate.experienceYears() >= vacancy.minExperienceYears();
        boolean salaryMatches = candidate.salaryExpectation().compareTo(vacancy.salaryBudgetMax()) <= 0;

        int score = (specializationMatches ? 1 : 0)
                + (experienceMatches ? 1 : 0)
                + (salaryMatches ? 1 : 0);

        List<CriterionResponse> criteria = List.of(
                new CriterionResponse(
                        "specialization",
                        specializationMatches,
                        specializationMatches
                                ? "Специализация совпадает"
                                : "Специализация не совпадает: " + candidate.specialization() + " != " + vacancy.specialization()),
                new CriterionResponse(
                        "experience",
                        experienceMatches,
                        experienceMatches
                                ? "Опыт достаточен"
                                : "Опыта недостаточно: " + candidate.experienceYears() + " < " + vacancy.minExperienceYears()),
                new CriterionResponse(
                        "salary",
                        salaryMatches,
                        salaryMatches
                                ? "Ожидания в пределах бюджета"
                                : "Ожидания превышают бюджет: " + candidate.salaryExpectation() + " > " + vacancy.salaryBudgetMax()));

        return new MatchResponse(
                candidate.id(),
                candidate.name(),
                candidate.specialization(),
                candidate.experienceYears(),
                candidate.salaryExpectation(),
                score,
                criteria);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/api/MatchingHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.MatchingService;

public final class MatchingHandler {

    private final MatchingService matchingService;

    public MatchingHandler(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    public Response list(Request request) {
        long vacancyId = Validator.parseId(request.pathParam("id"), "vacancyId");
        return Response.json(200, matchingService.listMatches(request.context(), vacancyId));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/MatchingModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.MatchingHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.MatchingService;

public final class MatchingModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        MatchingService service = new MatchingService(
                new VacancyRepository(context.dataSource()),
                new CandidateRepository(context.dataSource()));
        MatchingHandler handler = new MatchingHandler(service);

        router.add("GET", "/api/vacancies/{id}/matches", handler::list);
    }
}
```

Проверка:

```bash
curl http://localhost:8080/api/vacancies/1/matches -H 'X-Role: recruiter'
```

Ожидаемо для V1: K1 = 3, K2 = 2, K3 = 0, порядок K1, K2, K3. Для V2: K1 = 1, K3 = 1, K2 = 0, порядок K1, K3, K2.

## 8. Шаг 5. Кандидатуры, статусы и история

**Ветка:** `feature/04-application-flow`

**Исполнитель:** P5

**PR:** `[04] Applications: propose, accept, reject, history`

**Коммит:** `feat: add application workflow`

Что делает шаг: предложение кандидата, принятие, отклонение с причиной, история переходов, подтверждение офера с созданием чек-листа, выход на работу, закрытие вакансии. Чек-лист создаётся в этой же транзакции, но отдельные endpoints для его просмотра появятся на следующем шаге.


**Файл:** `src/main/java/ru/bridge360/domain/ApplicationHistory.java`

```java
package ru.bridge360.domain;

import java.time.Instant;

public record ApplicationHistory(
        long id,
        long applicationId,
        ApplicationStatus fromStatus,
        ApplicationStatus toStatus,
        String role,
        String reason,
        Instant createdAt) {
}
```

**Файл:** `src/main/java/ru/bridge360/domain/RelocationItem.java`

```java
package ru.bridge360.domain;

import java.time.Instant;

public record RelocationItem(
        long id,
        long applicationId,
        String itemName,
        boolean completed,
        Instant completedAt) {

    public RelocationItem withCompletion(boolean newCompleted, Instant newCompletedAt) {
        return new RelocationItem(id, applicationId, itemName, newCompleted, newCompletedAt);
    }
}
```

**Файл:** `src/main/java/ru/bridge360/dto/ApplicationDtos.java`

```java
package ru.bridge360.dto;

import ru.bridge360.domain.Application;
import ru.bridge360.domain.ApplicationHistory;

import java.math.BigDecimal;

public final class ApplicationDtos {

    private ApplicationDtos() {
    }

    public record CreateApplicationRequest(Long vacancyId, Long candidateId) {
    }

    public record RejectRequest(String reason) {
    }

    public record ApplicationResponse(long id, long vacancyId, long candidateId, String status) {

        public static ApplicationResponse from(Application application) {
            return new ApplicationResponse(
                    application.id(),
                    application.vacancyId(),
                    application.candidateId(),
                    application.status().dbValue());
        }
    }

    public record ApplicationListItem(
            long applicationId,
            long candidateId,
            String candidateName,
            String specialization,
            int experienceYears,
            BigDecimal salaryExpectation,
            String status) {
    }

    public record HistoryResponse(
            String fromStatus,
            String toStatus,
            String role,
            String reason,
            String createdAt) {

        public static HistoryResponse from(ApplicationHistory history) {
            return new HistoryResponse(
                    history.fromStatus() == null ? null : history.fromStatus().dbValue(),
                    history.toStatus().dbValue(),
                    history.role(),
                    history.reason(),
                    history.createdAt().toString());
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/repository/HistoryRepository.java`

```java
package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.ApplicationHistory;
import ru.bridge360.domain.ApplicationStatus;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public final class HistoryRepository {

    private final DataSource dataSource;

    public HistoryRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void insert(Connection connection, ApplicationHistory history) throws SQLException {
        String sql = """
                INSERT INTO application_history (application_id, from_status, to_status, role, reason, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, history.applicationId());
            if (history.fromStatus() == null) {
                statement.setNull(2, Types.VARCHAR);
            } else {
                statement.setString(2, history.fromStatus().dbValue());
            }
            statement.setString(3, history.toStatus().dbValue());
            statement.setString(4, history.role());
            statement.setString(5, history.reason());
            statement.setTimestamp(6, Timestamp.from(history.createdAt()));
            statement.executeUpdate();
        }
    }

    public List<ApplicationHistory> findByApplicationId(long applicationId) {
        String sql = "SELECT * FROM application_history WHERE application_id = ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<ApplicationHistory> result = new ArrayList<>();
                while (resultSet.next()) {
                    String from = resultSet.getString("from_status");
                    result.add(new ApplicationHistory(
                            resultSet.getLong("id"),
                            resultSet.getLong("application_id"),
                            from == null ? null : ApplicationStatus.fromDb(from),
                            ApplicationStatus.fromDb(resultSet.getString("to_status")),
                            resultSet.getString("role"),
                            resultSet.getString("reason"),
                            resultSet.getTimestamp("created_at").toInstant()));
                }
                return result;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot read application history", exception);
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/repository/RelocationRepository.java`

```java
package ru.bridge360.repository;

import ru.bridge360.db.DataAccessException;
import ru.bridge360.domain.RelocationItem;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class RelocationRepository {

    private final DataSource dataSource;

    public RelocationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void insertIfAbsent(Connection connection, long applicationId, String itemName) throws SQLException {
        String sql = """
                MERGE INTO relocation_items (application_id, item_name, completed)
                KEY (application_id, item_name)
                VALUES (?, ?, FALSE)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            statement.setString(2, itemName);
            statement.executeUpdate();
        }
    }

    public List<RelocationItem> findByApplicationId(long applicationId) {
        String sql = "SELECT * FROM relocation_items WHERE application_id = ? ORDER BY id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, applicationId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<RelocationItem> result = new ArrayList<>();
                while (resultSet.next()) {
                    result.add(map(resultSet));
                }
                return result;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot read relocation checklist", exception);
        }
    }

    public Optional<RelocationItem> findByIdForUpdate(Connection connection, long id) throws SQLException {
        String sql = "SELECT * FROM relocation_items WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    public void updateCompleted(Connection connection, long id, boolean completed, Instant completedAt) throws SQLException {
        String sql = "UPDATE relocation_items SET completed = ?, completed_at = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, completed);
            statement.setTimestamp(2, completedAt == null ? null : Timestamp.from(completedAt));
            statement.setLong(3, id);
            statement.executeUpdate();
        }
    }

    private RelocationItem map(ResultSet resultSet) throws SQLException {
        Timestamp completedAt = resultSet.getTimestamp("completed_at");
        return new RelocationItem(
                resultSet.getLong("id"),
                resultSet.getLong("application_id"),
                resultSet.getString("item_name"),
                resultSet.getBoolean("completed"),
                completedAt == null ? null : completedAt.toInstant());
    }
}
```

**Файл:** `src/main/java/ru/bridge360/service/ApplicationService.java`

```java
package ru.bridge360.service;

import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.common.error.ConflictException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.common.validation.Validator;
import ru.bridge360.db.DataAccessException;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.Application;
import ru.bridge360.domain.ApplicationHistory;
import ru.bridge360.domain.ApplicationStatus;
import ru.bridge360.domain.Role;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.dto.ApplicationDtos.ApplicationListItem;
import ru.bridge360.dto.ApplicationDtos.ApplicationResponse;
import ru.bridge360.dto.ApplicationDtos.CreateApplicationRequest;
import ru.bridge360.dto.ApplicationDtos.HistoryResponse;
import ru.bridge360.dto.ApplicationDtos.RejectRequest;
import ru.bridge360.http.RequestContext;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.repository.HistoryRepository;
import ru.bridge360.repository.RelocationRepository;
import ru.bridge360.repository.VacancyRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

public final class ApplicationService {

    private static final List<String> RELOCATION_ITEMS = List.of(
            "Разрешение на работу",
            "Виза",
            "Жильё",
            "Первичное обустройство");

    private final ApplicationRepository applicationRepository;
    private final VacancyRepository vacancyRepository;
    private final CandidateRepository candidateRepository;
    private final HistoryRepository historyRepository;
    private final RelocationRepository relocationRepository;
    private final TransactionTemplate transactionTemplate;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            VacancyRepository vacancyRepository,
            CandidateRepository candidateRepository,
            HistoryRepository historyRepository,
            RelocationRepository relocationRepository,
            TransactionTemplate transactionTemplate) {
        this.applicationRepository = applicationRepository;
        this.vacancyRepository = vacancyRepository;
        this.candidateRepository = candidateRepository;
        this.historyRepository = historyRepository;
        this.relocationRepository = relocationRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public ApplicationResponse propose(RequestContext context, CreateApplicationRequest request) {
        AccessGuard.requireRecruiter(context);
        Validator.requireId(request.vacancyId(), "vacancyId");
        Validator.requireId(request.candidateId(), "candidateId");
        try {
            return transactionTemplate.inTransaction(connection -> {
                Vacancy vacancy = vacancyRepository.findByIdForUpdate(connection, request.vacancyId())
                        .orElseThrow(() -> new NotFoundException("VACANCY_NOT_FOUND", "Vacancy not found"));
                requireVacancyOpen(vacancy);
                candidateRepository.findById(connection, request.candidateId())
                        .orElseThrow(() -> new NotFoundException("CANDIDATE_NOT_FOUND", "Candidate not found"));
                if (applicationRepository.existsByVacancyAndCandidate(connection, request.vacancyId(), request.candidateId())) {
                    throw new ConflictException("DUPLICATE_APPLICATION", "Candidate already proposed to this vacancy");
                }
                Instant now = Instant.now();
                Application application = new Application(
                        0,
                        request.vacancyId(),
                        request.candidateId(),
                        ApplicationStatus.PROPOSED,
                        now,
                        now);
                Application saved = applicationRepository.insert(connection, application);
                historyRepository.insert(connection, new ApplicationHistory(
                        0,
                        saved.id(),
                        null,
                        ApplicationStatus.PROPOSED,
                        "recruiter",
                        null,
                        now));
                return ApplicationResponse.from(saved);
            });
        } catch (DataAccessException exception) {
            if (exception.getCause() instanceof SQLException sqlException
                    && "23505".equals(sqlException.getSQLState())) {
                throw new ConflictException("DUPLICATE_APPLICATION", "Candidate already proposed to this vacancy");
            }
            throw exception;
        }
    }

    public ApplicationResponse accept(RequestContext context, long applicationId) {
        AccessGuard.requireCompany(context);
        return transactionTemplate.inTransaction(connection -> {
            Application application = findApplicationForUpdate(connection, applicationId);
            Vacancy vacancy = findVacancy(connection, application.vacancyId());
            AccessGuard.requireCompanyOwns(context, vacancy);
            requireVacancyOpen(vacancy);
            if (application.status() != ApplicationStatus.PROPOSED) {
                throw new ConflictException("INVALID_STATUS", "Only proposed application can be accepted");
            }
            Instant now = Instant.now();
            applicationRepository.updateStatus(connection, applicationId, ApplicationStatus.ACCEPTED, now);
            historyRepository.insert(connection, new ApplicationHistory(
                    0,
                    applicationId,
                    application.status(),
                    ApplicationStatus.ACCEPTED,
                    "company",
                    null,
                    now));
            return ApplicationResponse.from(application.withStatus(ApplicationStatus.ACCEPTED));
        });
    }

    public ApplicationResponse reject(RequestContext context, long applicationId, RejectRequest request) {
        AccessGuard.requireCompany(context);
        if (request.reason() == null || request.reason().isBlank()) {
            throw new BadRequestException("VALIDATION_ERROR", "Rejection reason must not be blank");
        }
        return transactionTemplate.inTransaction(connection -> {
            Application application = findApplicationForUpdate(connection, applicationId);
            Vacancy vacancy = findVacancy(connection, application.vacancyId());
            AccessGuard.requireCompanyOwns(context, vacancy);
            requireVacancyOpen(vacancy);
            if (application.status() != ApplicationStatus.PROPOSED) {
                throw new ConflictException("INVALID_STATUS", "Only proposed application can be rejected");
            }
            Instant now = Instant.now();
            applicationRepository.updateStatus(connection, applicationId, ApplicationStatus.REJECTED, now);
            historyRepository.insert(connection, new ApplicationHistory(
                    0,
                    applicationId,
                    application.status(),
                    ApplicationStatus.REJECTED,
                    "company",
                    request.reason().trim(),
                    now));
            return ApplicationResponse.from(application.withStatus(ApplicationStatus.REJECTED));
        });
    }

    public ApplicationResponse confirmOffer(RequestContext context, long applicationId) {
        AccessGuard.requireCompany(context);
        return transactionTemplate.inTransaction(connection -> {
            Application application = findApplicationForUpdate(connection, applicationId);
            Vacancy vacancy = findVacancy(connection, application.vacancyId());
            AccessGuard.requireCompanyOwns(context, vacancy);
            requireVacancyOpen(vacancy);
            if (application.status() == ApplicationStatus.OFFER_CONFIRMED) {
                throw new ConflictException("ALREADY_CONFIRMED", "Offer is already confirmed");
            }
            if (application.status() != ApplicationStatus.ACCEPTED) {
                throw new ConflictException("INVALID_STATUS", "Offer can be confirmed only for accepted application");
            }
            Instant now = Instant.now();
            applicationRepository.updateStatus(connection, applicationId, ApplicationStatus.OFFER_CONFIRMED, now);
            for (String itemName : RELOCATION_ITEMS) {
                relocationRepository.insertIfAbsent(connection, applicationId, itemName);
            }
            historyRepository.insert(connection, new ApplicationHistory(
                    0,
                    applicationId,
                    application.status(),
                    ApplicationStatus.OFFER_CONFIRMED,
                    "company",
                    null,
                    now));
            return ApplicationResponse.from(application.withStatus(ApplicationStatus.OFFER_CONFIRMED));
        });
    }

    public ApplicationResponse start(RequestContext context, long applicationId) {
        AccessGuard.requireRecruiter(context);
        return transactionTemplate.inTransaction(connection -> {
            Application application = findApplicationForUpdate(connection, applicationId);
            Vacancy vacancy = findVacancy(connection, application.vacancyId());
            requireVacancyOpen(vacancy);
            if (application.status() != ApplicationStatus.OFFER_CONFIRMED) {
                throw new ConflictException("INVALID_STATUS", "Only offer_confirmed application can be started");
            }
            Instant now = Instant.now();
            applicationRepository.updateStatus(connection, applicationId, ApplicationStatus.STARTED, now);
            historyRepository.insert(connection, new ApplicationHistory(
                    0,
                    applicationId,
                    application.status(),
                    ApplicationStatus.STARTED,
                    "recruiter",
                    null,
                    now));
            return ApplicationResponse.from(application.withStatus(ApplicationStatus.STARTED));
        });
    }

    public List<ApplicationListItem> listByVacancy(RequestContext context, long vacancyId) {
        Vacancy vacancy = vacancyRepository.findById(vacancyId)
                .orElseThrow(() -> new NotFoundException("VACANCY_NOT_FOUND", "Vacancy not found"));
        if (context.role() == Role.COMPANY) {
            AccessGuard.requireCompanyOwns(context, vacancy);
        } else {
            AccessGuard.requireRecruiter(context);
        }
        return applicationRepository.findByVacancyIdWithCandidate(vacancyId).stream()
                .map(row -> new ApplicationListItem(
                        row.applicationId(),
                        row.candidateId(),
                        row.candidateName(),
                        row.specialization(),
                        row.experienceYears(),
                        row.salaryExpectation(),
                        row.status()))
                .toList();
    }

    public List<HistoryResponse> history(RequestContext context, long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("APPLICATION_NOT_FOUND", "Application not found"));
        Vacancy vacancy = vacancyRepository.findById(application.vacancyId())
                .orElseThrow(() -> new NotFoundException("VACANCY_NOT_FOUND", "Vacancy not found"));
        if (context.role() == Role.COMPANY) {
            AccessGuard.requireCompanyOwns(context, vacancy);
        } else {
            AccessGuard.requireRecruiter(context);
        }
        return historyRepository.findByApplicationId(applicationId).stream()
                .map(HistoryResponse::from)
                .toList();
    }

    private Application findApplicationForUpdate(Connection connection, long applicationId) throws SQLException {
        return applicationRepository.findByIdForUpdate(connection, applicationId)
                .orElseThrow(() -> new NotFoundException("APPLICATION_NOT_FOUND", "Application not found"));
    }

    private Vacancy findVacancy(Connection connection, long vacancyId) throws SQLException {
        return vacancyRepository.findById(connection, vacancyId)
                .orElseThrow(() -> new NotFoundException("VACANCY_NOT_FOUND", "Vacancy not found"));
    }

    private static void requireVacancyOpen(Vacancy vacancy) {
        if (vacancy.status() != VacancyStatus.OPEN) {
            throw new ConflictException("VACANCY_CLOSED", "Vacancy is closed");
        }
    }
}
```

**Файл:** `src/main/java/ru/bridge360/api/ApplicationHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.dto.ApplicationDtos.CreateApplicationRequest;
import ru.bridge360.dto.ApplicationDtos.RejectRequest;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.ApplicationService;

public final class ApplicationHandler {

    private final ApplicationService applicationService;

    public ApplicationHandler(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    public Response propose(Request request) {
        return Response.json(201, applicationService.propose(request.context(), request.body(CreateApplicationRequest.class)));
    }

    public Response listByVacancy(Request request) {
        long vacancyId = Validator.parseId(request.pathParam("id"), "vacancyId");
        return Response.json(200, applicationService.listByVacancy(request.context(), vacancyId));
    }

    public Response accept(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.accept(request.context(), id));
    }

    public Response reject(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.reject(request.context(), id, request.body(RejectRequest.class)));
    }

    public Response confirmOffer(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.confirmOffer(request.context(), id));
    }

    public Response start(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.start(request.context(), id));
    }

    public Response history(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.history(request.context(), id));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/ApplicationModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.ApplicationHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.repository.HistoryRepository;
import ru.bridge360.repository.RelocationRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.ApplicationService;

public final class ApplicationModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        ApplicationService service = new ApplicationService(
                applicationRepository,
                new VacancyRepository(context.dataSource()),
                new CandidateRepository(context.dataSource()),
                new HistoryRepository(context.dataSource()),
                new RelocationRepository(context.dataSource()),
                context.transactionTemplate());
        ApplicationHandler handler = new ApplicationHandler(service);

        router.add("POST", "/api/applications", handler::propose);
        router.add("GET", "/api/vacancies/{id}/applications", handler::listByVacancy);
        router.add("POST", "/api/applications/{id}/accept", handler::accept);
        router.add("POST", "/api/applications/{id}/reject", handler::reject);
        router.add("POST", "/api/applications/{id}/confirm-offer", handler::confirmOffer);
        router.add("POST", "/api/applications/{id}/start", handler::start);
        router.add("GET", "/api/applications/{id}/history", handler::history);
    }
}
```

Проверка полного пути:

```bash
curl -X POST http://localhost:8080/api/applications \
  -H 'Content-Type: application/json' -H 'X-Role: recruiter' \
  -d '{"vacancyId":1,"candidateId":1}'

curl -X POST http://localhost:8080/api/applications/1/accept -H 'X-Role: company' -H 'X-Company-Id: 1'
curl -X POST http://localhost:8080/api/applications/1/confirm-offer -H 'X-Role: company' -H 'X-Company-Id: 1'
curl http://localhost:8080/api/applications/1/history -H 'X-Role: recruiter'
```

Ожидаемо: статусы `proposed -> accepted -> offer_confirmed`, история из трёх записей, чек-лист создан. Повторное предложение пары даёт `409`.

## 9. Шаг 6. Чек-лист релокации

**Ветка:** `feature/05-offer-relocation`

**Исполнитель:** P5

**PR:** `[05] Offer confirmation and relocation checklist`

**Коммит:** `feat: add offer confirmation and relocation checklist`

Что делает шаг: просмотр чек-листа и отметка пунктов. Сами четыре пункта уже создаются при подтверждении офера на шаге 5. Отметки доступны и после выхода на работу и закрытия вакансии.


**Файл:** `src/main/java/ru/bridge360/dto/RelocationDtos.java`

```java
package ru.bridge360.dto;

import ru.bridge360.domain.RelocationItem;

public final class RelocationDtos {

    private RelocationDtos() {
    }

    public record RelocationItemResponse(long id, String itemName, boolean completed) {

        public static RelocationItemResponse from(RelocationItem item) {
            return new RelocationItemResponse(item.id(), item.itemName(), item.completed());
        }
    }

    public record UpdateRelocationItemRequest(Boolean completed) {
    }
}
```

**Файл:** `src/main/java/ru/bridge360/service/RelocationService.java`

```java
package ru.bridge360.service;

import ru.bridge360.common.error.BadRequestException;
import ru.bridge360.common.error.NotFoundException;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.domain.RelocationItem;
import ru.bridge360.dto.RelocationDtos.RelocationItemResponse;
import ru.bridge360.dto.RelocationDtos.UpdateRelocationItemRequest;
import ru.bridge360.http.RequestContext;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.RelocationRepository;

import java.time.Instant;
import java.util.List;

public final class RelocationService {

    private final RelocationRepository relocationRepository;
    private final ApplicationRepository applicationRepository;
    private final TransactionTemplate transactionTemplate;

    public RelocationService(
            RelocationRepository relocationRepository,
            ApplicationRepository applicationRepository,
            TransactionTemplate transactionTemplate) {
        this.relocationRepository = relocationRepository;
        this.applicationRepository = applicationRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public List<RelocationItemResponse> list(RequestContext context, long applicationId) {
        AccessGuard.requireRecruiter(context);
        applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("APPLICATION_NOT_FOUND", "Application not found"));
        return relocationRepository.findByApplicationId(applicationId).stream()
                .map(RelocationItemResponse::from)
                .toList();
    }

    public RelocationItemResponse update(RequestContext context, long itemId, UpdateRelocationItemRequest request) {
        AccessGuard.requireRecruiter(context);
        if (request.completed() == null) {
            throw new BadRequestException("VALIDATION_ERROR", "completed must be true or false");
        }
        return transactionTemplate.inTransaction(connection -> {
            RelocationItem item = relocationRepository.findByIdForUpdate(connection, itemId)
                    .orElseThrow(() -> new NotFoundException("RELOCATION_ITEM_NOT_FOUND", "Relocation item not found"));
            if (item.completed() == request.completed()) {
                return RelocationItemResponse.from(item);
            }
            Instant completedAt = request.completed() ? Instant.now() : null;
            relocationRepository.updateCompleted(connection, itemId, request.completed(), completedAt);
            return RelocationItemResponse.from(item.withCompletion(request.completed(), completedAt));
        });
    }
}
```

**Файл:** `src/main/java/ru/bridge360/api/RelocationHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.dto.RelocationDtos.UpdateRelocationItemRequest;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.RelocationService;

public final class RelocationHandler {

    private final RelocationService relocationService;

    public RelocationHandler(RelocationService relocationService) {
        this.relocationService = relocationService;
    }

    public Response list(Request request) {
        long applicationId = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, relocationService.list(request.context(), applicationId));
    }

    public Response update(Request request) {
        long itemId = Validator.parseId(request.pathParam("id"), "itemId");
        return Response.json(200, relocationService.update(
                request.context(),
                itemId,
                request.body(UpdateRelocationItemRequest.class)));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/RelocationModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.RelocationHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.RelocationRepository;
import ru.bridge360.service.RelocationService;

public final class RelocationModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        RelocationService service = new RelocationService(
                new RelocationRepository(context.dataSource()),
                new ApplicationRepository(context.dataSource()),
                context.transactionTemplate());
        RelocationHandler handler = new RelocationHandler(service);

        router.add("GET", "/api/applications/{id}/relocation", handler::list);
        router.add("PATCH", "/api/relocation-items/{id}", handler::update);
    }
}
```

Проверка:

```bash
curl http://localhost:8080/api/applications/1/relocation -H 'X-Role: recruiter'
curl -X PATCH http://localhost:8080/api/relocation-items/1 \
  -H 'Content-Type: application/json' -H 'X-Role: recruiter' \
  -d '{"completed":true}'
```

Ожидаемо: четыре пункта, повторная отметка не создаёт дубликат.

## 10. Шаг 7. Сводная аналитика

**Ветка:** `feature/06-analytics`

**Исполнитель:** P6

**PR:** `[06] Summary analytics`

**Коммит:** `feat: add summary analytics`

Что делает шаг: количество вакансий в `open/closed` и кандидатур в `proposed/accepted/rejected/offer_confirmed/started`. Рекрутер видит всё, компания - только свои данные.


**Файл:** `src/main/java/ru/bridge360/dto/AnalyticsDtos.java`

```java
package ru.bridge360.dto;

public final class AnalyticsDtos {

    private AnalyticsDtos() {
    }

    public record VacancyCounts(long open, long closed) {
    }

    public record ApplicationCounts(long proposed, long accepted, long rejected, long offerConfirmed, long started) {
    }

    public record AnalyticsResponse(VacancyCounts vacancies, ApplicationCounts applications) {
    }

    public record VacancyAnalyticsResponse(long vacancyId, String title, long proposals) {
    }
}
```

**Файл:** `src/main/java/ru/bridge360/service/AnalyticsService.java`

```java
package ru.bridge360.service;

import ru.bridge360.domain.ApplicationStatus;
import ru.bridge360.domain.Role;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.dto.AnalyticsDtos.AnalyticsResponse;
import ru.bridge360.dto.AnalyticsDtos.ApplicationCounts;
import ru.bridge360.dto.AnalyticsDtos.VacancyCounts;
import ru.bridge360.http.RequestContext;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.VacancyRepository;

public final class AnalyticsService {

    private final VacancyRepository vacancyRepository;
    private final ApplicationRepository applicationRepository;

    public AnalyticsService(VacancyRepository vacancyRepository, ApplicationRepository applicationRepository) {
        this.vacancyRepository = vacancyRepository;
        this.applicationRepository = applicationRepository;
    }

    public AnalyticsResponse summary(RequestContext context) {
        if (context.role() == Role.COMPANY) {
            return new AnalyticsResponse(
                    new VacancyCounts(
                            vacancyRepository.countByStatusAndCompany(VacancyStatus.OPEN, context.companyId()),
                            vacancyRepository.countByStatusAndCompany(VacancyStatus.CLOSED, context.companyId())),
                    new ApplicationCounts(
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.PROPOSED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.ACCEPTED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.REJECTED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.OFFER_CONFIRMED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.STARTED, context.companyId())));
        }
        AccessGuard.requireRecruiter(context);
        return new AnalyticsResponse(
                new VacancyCounts(
                        vacancyRepository.countByStatus(VacancyStatus.OPEN),
                        vacancyRepository.countByStatus(VacancyStatus.CLOSED)),
                new ApplicationCounts(
                        applicationRepository.countByStatus(ApplicationStatus.PROPOSED),
                        applicationRepository.countByStatus(ApplicationStatus.ACCEPTED),
                        applicationRepository.countByStatus(ApplicationStatus.REJECTED),
                        applicationRepository.countByStatus(ApplicationStatus.OFFER_CONFIRMED),
                        applicationRepository.countByStatus(ApplicationStatus.STARTED)));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/api/AnalyticsHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.AnalyticsService;

public final class AnalyticsHandler {

    private final AnalyticsService analyticsService;

    public AnalyticsHandler(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    public Response summary(Request request) {
        return Response.json(200, analyticsService.summary(request.context()));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/AnalyticsModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.AnalyticsHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.AnalyticsService;

public final class AnalyticsModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        AnalyticsService service = new AnalyticsService(
                new VacancyRepository(context.dataSource()),
                new ApplicationRepository(context.dataSource()));
        AnalyticsHandler handler = new AnalyticsHandler(service);

        router.add("GET", "/api/analytics/summary", handler::summary);
    }
}
```

Проверка:

```bash
curl http://localhost:8080/api/analytics/summary -H 'X-Role: recruiter'
curl http://localhost:8080/api/analytics/summary -H 'X-Role: company' -H 'X-Company-Id: 1'
```

Ожидаемо: счётчики по текущим статусам, без двойного подсчёта истории.

## 11. Шаг 8. Тесты, документация и демо

**Ветка:** `feature/07-tests-docs-demo`

**Исполнитель:** P1 + P2 + P6

**PR:** `[07] Integration tests, API docs, demo and CI`

**Коммит:** `test: add integration tests and docs`

Что делает шаг: полный набор тестов, тест-харнесс, CI, Docker, скрипты демо и Postman. После этого `mvn test` должен дать 11 зелёных тестов.

### 11.1. Тестовая инфраструктура


**Файл:** `src/test/java/ru/bridge360/integration/ApiTestServer.java`

```java
package ru.bridge360.integration;

import com.zaxxer.hikari.HikariDataSource;
import ru.bridge360.config.AppConfig;
import ru.bridge360.config.DataSourceFactory;
import ru.bridge360.db.SchemaInitializer;
import ru.bridge360.db.TransactionTemplate;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.HttpServerApp;
import ru.bridge360.http.Router;
import ru.bridge360.module.AnalyticsModule;
import ru.bridge360.module.ApplicationModule;
import ru.bridge360.module.CandidateModule;
import ru.bridge360.module.MatchingModule;
import ru.bridge360.module.Module;
import ru.bridge360.module.RelocationModule;
import ru.bridge360.module.VacancyModule;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.UUID;

public final class ApiTestServer implements AutoCloseable {

    private final HikariDataSource dataSource;
    private final HttpServerApp server;
    private final String baseUrl;

    private ApiTestServer(HikariDataSource dataSource, HttpServerApp server, String baseUrl) {
        this.dataSource = dataSource;
        this.server = server;
        this.baseUrl = baseUrl;
    }

    public static ApiTestServer start() {
        return start("jdbc:h2:mem:test-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    }

    public static ApiTestServer start(String dbUrl) {
        AppConfig config = new AppConfig(0, dbUrl, "sa", "", "*");
        HikariDataSource dataSource = DataSourceFactory.create(config);
        SchemaInitializer.initialize(dataSource);
        AppContext context = new AppContext(dataSource, new TransactionTemplate(dataSource), config);
        Router router = new Router(config.corsOrigin());
        List<Module> modules = List.of(
                new VacancyModule(),
                new CandidateModule(),
                new MatchingModule(),
                new ApplicationModule(),
                new RelocationModule(),
                new AnalyticsModule());
        modules.forEach(module -> module.register(router, context));
        try {
            HttpServerApp server = new HttpServerApp(0, router);
            server.start();
            return new ApiTestServer(dataSource, server, "http://localhost:" + server.port());
        } catch (IOException exception) {
            dataSource.close();
            throw new UncheckedIOException(exception);
        }
    }

    public String baseUrl() {
        return baseUrl;
    }

    @Override
    public void close() {
        server.stop();
        dataSource.close();
    }
}
```

**Файл:** `src/test/java/ru/bridge360/support/HttpClientHelper.java`

```java
package ru.bridge360.support;

import ru.bridge360.http.Json;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class HttpClientHelper {

    private final String baseUrl;
    private final HttpClient client = HttpClient.newHttpClient();

    public HttpClientHelper(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public HttpResult get(String path, String role, Long companyId) {
        return send("GET", path, role, companyId, null);
    }

    public HttpResult post(String path, String role, Long companyId, Object body) {
        return send("POST", path, role, companyId, body);
    }

    public HttpResult patch(String path, String role, Long companyId, Object body) {
        return send("PATCH", path, role, companyId, body);
    }

    private HttpResult send(String method, String path, String role, Long companyId, Object body) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .header("X-Role", role);
            if (companyId != null) {
                builder.header("X-Company-Id", companyId.toString());
            }
            if (body == null) {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                builder.header("Content-Type", "application/json");
                builder.method(method, HttpRequest.BodyPublishers.ofString(Json.write(body)));
            }
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return new HttpResult(response.statusCode(), response.body());
        } catch (Exception exception) {
            throw new IllegalStateException("HTTP call failed: " + method + " " + path, exception);
        }
    }

    public record HttpResult(int status, String body) {

        public <T> T json(Class<T> type) {
            try {
                return Json.MAPPER.readValue(body, type);
            } catch (Exception exception) {
                throw new IllegalStateException("Cannot parse JSON: " + body, exception);
            }
        }
    }
}
```

**Файл:** `src/test/java/ru/bridge360/support/TestData.java`

```java
package ru.bridge360.support;

import ru.bridge360.dto.ApplicationDtos.ApplicationResponse;
import ru.bridge360.dto.ApplicationDtos.CreateApplicationRequest;
import ru.bridge360.dto.ApplicationDtos.RejectRequest;
import ru.bridge360.dto.CandidateDtos.CandidateResponse;
import ru.bridge360.dto.CandidateDtos.CreateCandidateRequest;
import ru.bridge360.dto.VacancyDtos.CreateVacancyRequest;
import ru.bridge360.dto.VacancyDtos.VacancyResponse;

import java.math.BigDecimal;

public final class TestData {

    private final HttpClientHelper client;

    public TestData(HttpClientHelper client) {
        this.client = client;
    }

    public long createVacancy(long companyId, String title, String specialization, int minExperienceYears, String salaryBudgetMax) {
        HttpClientHelper.HttpResult result = client.post("/api/vacancies", "company", companyId,
                new CreateVacancyRequest(title, specialization, minExperienceYears, new BigDecimal(salaryBudgetMax)));
        if (result.status() != 201) {
            throw new IllegalStateException("Cannot create vacancy: " + result.status() + " " + result.body());
        }
        return result.json(VacancyResponse.class).id();
    }

    public long createCandidate(String name, String specialization, int experienceYears, String salaryExpectation) {
        HttpClientHelper.HttpResult result = client.post("/api/candidates", "recruiter", null,
                new CreateCandidateRequest(name, specialization, experienceYears, new BigDecimal(salaryExpectation)));
        if (result.status() != 201) {
            throw new IllegalStateException("Cannot create candidate: " + result.status() + " " + result.body());
        }
        return result.json(CandidateResponse.class).id();
    }

    public long propose(long vacancyId, long candidateId) {
        HttpClientHelper.HttpResult result = proposeResult(vacancyId, candidateId);
        if (result.status() != 201) {
            throw new IllegalStateException("Cannot propose candidate: " + result.status() + " " + result.body());
        }
        return result.json(ApplicationResponse.class).id();
    }

    public HttpClientHelper.HttpResult proposeResult(long vacancyId, long candidateId) {
        return client.post("/api/applications", "recruiter", null,
                new CreateApplicationRequest(vacancyId, candidateId));
    }

    public HttpClientHelper.HttpResult accept(long applicationId, long companyId) {
        return client.post("/api/applications/" + applicationId + "/accept", "company", companyId, null);
    }

    public HttpClientHelper.HttpResult reject(long applicationId, long companyId, String reason) {
        return client.post("/api/applications/" + applicationId + "/reject", "company", companyId,
                new RejectRequest(reason));
    }

    public HttpClientHelper.HttpResult confirmOffer(long applicationId, long companyId) {
        return client.post("/api/applications/" + applicationId + "/confirm-offer", "company", companyId, null);
    }

    public HttpClientHelper.HttpResult start(long applicationId) {
        return client.post("/api/applications/" + applicationId + "/start", "recruiter", null, null);
    }

    public HttpClientHelper.HttpResult closeVacancy(long vacancyId) {
        return client.post("/api/vacancies/" + vacancyId + "/close", "recruiter", null, null);
    }
}
```
### 11.2. Unit-тесты


**Файл:** `src/test/java/ru/bridge360/unit/MatchingServiceTest.java`

```java
package ru.bridge360.unit;

import org.junit.jupiter.api.Test;
import ru.bridge360.domain.Candidate;
import ru.bridge360.domain.Vacancy;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.dto.MatchingDtos.MatchResponse;
import ru.bridge360.service.MatchingService;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class MatchingServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void calculatesScoresForJavaVacancy() {
        Vacancy javaVacancy = vacancy("Java", 3, "200000");
        Candidate ivan = candidate(1, "Иван", "Java", 4, "180000");
        Candidate anna = candidate(2, "Анна", "Java", 1, "190000");
        Candidate oleg = candidate(3, "Олег", "QA", 1, "230000");

        assertThat(MatchingService.evaluate(javaVacancy, ivan).score()).isEqualTo(3);
        assertThat(MatchingService.evaluate(javaVacancy, anna).score()).isEqualTo(2);
        assertThat(MatchingService.evaluate(javaVacancy, oleg).score()).isEqualTo(0);
    }

    @Test
    void calculatesScoresForQaVacancyWithTie() {
        Vacancy qaVacancy = vacancy("QA", 2, "150000");
        Candidate ivan = candidate(1, "Иван", "Java", 4, "180000");
        Candidate anna = candidate(2, "Анна", "Java", 1, "190000");
        Candidate oleg = candidate(3, "Олег", "QA", 1, "230000");

        assertThat(MatchingService.evaluate(qaVacancy, ivan).score()).isEqualTo(1);
        assertThat(MatchingService.evaluate(qaVacancy, anna).score()).isEqualTo(0);
        assertThat(MatchingService.evaluate(qaVacancy, oleg).score()).isEqualTo(1);
    }

    @Test
    void explainsEveryCriterion() {
        MatchResponse result = MatchingService.evaluate(
                vacancy("Java", 3, "200000"),
                candidate(1, "Анна", "Java", 1, "190000"));

        assertThat(result.criteria()).hasSize(3);
        assertThat(result.criteria()).extracting(criterion -> criterion.name())
                .containsExactly("specialization", "experience", "salary");
        assertThat(result.criteria()).extracting(criterion -> criterion.passed())
                .containsExactly(true, false, true);
    }

    private static Vacancy vacancy(String specialization, int minExperience, String budget) {
        return new Vacancy(1, 1, "Vacancy", specialization, minExperience, new BigDecimal(budget),
                VacancyStatus.OPEN, NOW, NOW);
    }

    private static Candidate candidate(long id, String name, String specialization, int experience, String salary) {
        return new Candidate(id, name, specialization, experience, new BigDecimal(salary), NOW);
    }
}
```

**Файл:** `src/test/java/ru/bridge360/unit/ApplicationStatusTest.java`

```java
package ru.bridge360.unit;

import org.junit.jupiter.api.Test;
import ru.bridge360.domain.ApplicationStatus;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationStatusTest {

    @Test
    void allowsOnlyDocumentedTransitions() {
        assertThat(ApplicationStatus.PROPOSED.canTransitionTo(ApplicationStatus.ACCEPTED)).isTrue();
        assertThat(ApplicationStatus.PROPOSED.canTransitionTo(ApplicationStatus.REJECTED)).isTrue();
        assertThat(ApplicationStatus.PROPOSED.canTransitionTo(ApplicationStatus.OFFER_CONFIRMED)).isFalse();

        assertThat(ApplicationStatus.ACCEPTED.canTransitionTo(ApplicationStatus.OFFER_CONFIRMED)).isTrue();
        assertThat(ApplicationStatus.ACCEPTED.canTransitionTo(ApplicationStatus.STARTED)).isFalse();

        assertThat(ApplicationStatus.OFFER_CONFIRMED.canTransitionTo(ApplicationStatus.STARTED)).isTrue();

        assertThat(ApplicationStatus.REJECTED.canTransitionTo(ApplicationStatus.ACCEPTED)).isFalse();
        assertThat(ApplicationStatus.STARTED.canTransitionTo(ApplicationStatus.OFFER_CONFIRMED)).isFalse();
    }
}
```
### 11.3. Интеграционные тесты


**Файл:** `src/test/java/ru/bridge360/integration/MatchingApiTest.java`

```java
package ru.bridge360.integration;

import org.junit.jupiter.api.Test;
import ru.bridge360.dto.MatchingDtos.MatchResponse;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class MatchingApiTest {

    @Test
    void returnsExpectedScoresAndOrderForBothVacancies() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long v1 = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long v2 = data.createVacancy(2, "QA-инженер", "QA", 2, "150000");
            long k1 = data.createCandidate("Иван", "Java", 4, "180000");
            long k2 = data.createCandidate("Анна", "Java", 1, "190000");
            long k3 = data.createCandidate("Олег", "QA", 1, "230000");

            HttpClientHelper.HttpResult v1Result = client.get("/api/vacancies/" + v1 + "/matches", "recruiter", null);
            assertThat(v1Result.status()).isEqualTo(200);
            MatchResponse[] v1Matches = v1Result.json(MatchResponse[].class);
            assertThat(v1Matches).extracting(MatchResponse::candidateId).containsExactly(k1, k2, k3);
            assertThat(v1Matches).extracting(MatchResponse::score).containsExactly(3, 2, 0);
            assertThat(v1Matches[0].criteria()).hasSize(3);
            assertThat(v1Matches[0].criteria()).allMatch(criterion -> criterion.passed());

            HttpClientHelper.HttpResult v2Result = client.get("/api/vacancies/" + v2 + "/matches", "recruiter", null);
            assertThat(v2Result.status()).isEqualTo(200);
            MatchResponse[] v2Matches = v2Result.json(MatchResponse[].class);
            assertThat(v2Matches).extracting(MatchResponse::candidateId).containsExactly(k1, k3, k2);
            assertThat(v2Matches).extracting(MatchResponse::score).containsExactly(1, 1, 0);
        }
    }
}
```

**Файл:** `src/test/java/ru/bridge360/integration/ApplicationFlowApiTest.java`

```java
package ru.bridge360.integration;

import org.junit.jupiter.api.Test;
import ru.bridge360.dto.AnalyticsDtos.AnalyticsResponse;
import ru.bridge360.dto.ApplicationDtos.HistoryResponse;
import ru.bridge360.dto.RelocationDtos.RelocationItemResponse;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.HttpClientHelper.HttpResult;
import ru.bridge360.support.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationFlowApiTest {

    @Test
    void completesHappyPathFromProposalToVacancyClose() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long vacancyId = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long candidateId = data.createCandidate("Иван", "Java", 4, "180000");
            long applicationId = data.propose(vacancyId, candidateId);

            assertThat(data.accept(applicationId, 1).status()).isEqualTo(200);
            assertThat(data.confirmOffer(applicationId, 1).status()).isEqualTo(200);

            HttpResult relocation = client.get("/api/applications/" + applicationId + "/relocation", "recruiter", null);
            assertThat(relocation.status()).isEqualTo(200);
            RelocationItemResponse[] items = relocation.json(RelocationItemResponse[].class);
            assertThat(items).hasSize(4);
            assertThat(items).allMatch(item -> !item.completed());

            assertThat(client.patch("/api/relocation-items/" + items[0].id(), "recruiter", null,
                    new ru.bridge360.dto.RelocationDtos.UpdateRelocationItemRequest(true)).status()).isEqualTo(200);
            assertThat(client.patch("/api/relocation-items/" + items[0].id(), "recruiter", null,
                    new ru.bridge360.dto.RelocationDtos.UpdateRelocationItemRequest(true)).status()).isEqualTo(200);

            assertThat(data.start(applicationId).status()).isEqualTo(200);
            assertThat(data.closeVacancy(vacancyId).status()).isEqualTo(200);

            HttpResult history = client.get("/api/applications/" + applicationId + "/history", "recruiter", null);
            assertThat(history.status()).isEqualTo(200);
            HistoryResponse[] historyItems = history.json(HistoryResponse[].class);
            assertThat(historyItems).extracting(HistoryResponse::toStatus)
                    .containsExactly("proposed", "accepted", "offer_confirmed", "started");

            HttpResult analytics = client.get("/api/analytics/summary", "recruiter", null);
            assertThat(analytics.status()).isEqualTo(200);
            AnalyticsResponse summary = analytics.json(AnalyticsResponse.class);
            assertThat(summary.vacancies().open()).isZero();
            assertThat(summary.vacancies().closed()).isEqualTo(1);
            assertThat(summary.applications().started()).isEqualTo(1);
        }
    }

    @Test
    void rejectsInvalidTransitionsAndDuplicates() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long vacancyId = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long candidateId = data.createCandidate("Иван", "Java", 4, "180000");
            long applicationId = data.propose(vacancyId, candidateId);

            assertThat(data.proposeResult(vacancyId, candidateId).status()).isEqualTo(409);
            assertThat(data.confirmOffer(applicationId, 1).status()).isEqualTo(409);
            assertThat(data.closeVacancy(vacancyId).status()).isEqualTo(409);

            assertThat(data.accept(applicationId, 1).status()).isEqualTo(200);
            assertThat(data.accept(applicationId, 1).status()).isEqualTo(409);
            assertThat(data.confirmOffer(applicationId, 1).status()).isEqualTo(200);
            assertThat(data.confirmOffer(applicationId, 1).status()).isEqualTo(409);
        }
    }

    @Test
    void rejectsWithReasonAndKeepsChecklistEditableAfterClose() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long vacancyId = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long candidateId = data.createCandidate("Иван", "Java", 4, "180000");
            long applicationId = data.propose(vacancyId, candidateId);

            assertThat(data.reject(applicationId, 1, "  ").status()).isEqualTo(400);
            assertThat(data.reject(applicationId, 1, "Не подходит по специализации").status()).isEqualTo(200);

            HttpResult history = client.get("/api/applications/" + applicationId + "/history", "recruiter", null);
            HistoryResponse[] historyItems = history.json(HistoryResponse[].class);
            assertThat(historyItems).anyMatch(item ->
                    "rejected".equals(item.toStatus()) && item.reason() != null && !item.reason().isBlank());

            long vacancy2 = data.createVacancy(2, "QA-инженер", "QA", 2, "150000");
            long candidate2 = data.createCandidate("Олег", "QA", 1, "230000");
            long application2 = data.propose(vacancy2, candidate2);
            assertThat(data.accept(application2, 2).status()).isEqualTo(200);
            assertThat(data.confirmOffer(application2, 2).status()).isEqualTo(200);
            assertThat(data.start(application2).status()).isEqualTo(200);
            assertThat(data.closeVacancy(vacancy2).status()).isEqualTo(200);

            HttpResult relocation = client.get("/api/applications/" + application2 + "/relocation", "recruiter", null);
            RelocationItemResponse[] items = relocation.json(RelocationItemResponse[].class);
            assertThat(client.patch("/api/relocation-items/" + items[0].id(), "recruiter", null,
                    new ru.bridge360.dto.RelocationDtos.UpdateRelocationItemRequest(true)).status()).isEqualTo(200);

            assertThat(data.proposeResult(vacancy2, candidateId).status()).isEqualTo(409);
        }
    }
}
```

**Файл:** `src/test/java/ru/bridge360/integration/AccessControlApiTest.java`

```java
package ru.bridge360.integration;

import org.junit.jupiter.api.Test;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class AccessControlApiTest {

    @Test
    void isolatesCompaniesAndRoles() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long vacancy1 = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long candidate1 = data.createCandidate("Иван", "Java", 4, "180000");

            assertThat(client.get("/api/vacancies/" + vacancy1, "company", 2L).status()).isEqualTo(403);
            assertThat(client.get("/api/vacancies/" + vacancy1 + "/applications", "company", 2L).status()).isEqualTo(403);
            assertThat(client.get("/api/candidates/" + candidate1, "company", 1L).status()).isEqualTo(403);

            long applicationId = data.propose(vacancy1, candidate1);
            assertThat(client.get("/api/candidates/" + candidate1, "company", 1L).status()).isEqualTo(200);
            assertThat(client.get("/api/candidates/" + candidate1, "company", 2L).status()).isEqualTo(403);

            assertThat(client.post("/api/applications/" + applicationId + "/accept", "recruiter", null, null).status())
                    .isEqualTo(403);
            assertThat(client.post("/api/candidates", "company", 1L,
                    new ru.bridge360.dto.CandidateDtos.CreateCandidateRequest("X", "Java", 1, java.math.BigDecimal.TEN)).status())
                    .isEqualTo(403);
            assertThat(client.post("/api/applications", "company", 1L,
                    new ru.bridge360.dto.ApplicationDtos.CreateApplicationRequest(vacancy1, candidate1)).status())
                    .isEqualTo(403);
            assertThat(client.post("/api/applications/" + applicationId + "/accept", "company", 2L, null).status())
                    .isEqualTo(403);
        }
    }
}
```

**Файл:** `src/test/java/ru/bridge360/integration/AnalyticsApiTest.java`

```java
package ru.bridge360.integration;

import org.junit.jupiter.api.Test;
import ru.bridge360.dto.AnalyticsDtos.AnalyticsResponse;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyticsApiTest {

    @Test
    void countsCurrentStatusesForRecruiterAndCompany() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long vacancy1 = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long vacancy2 = data.createVacancy(2, "QA-инженер", "QA", 2, "150000");
            long candidate1 = data.createCandidate("Иван", "Java", 4, "180000");
            long candidate2 = data.createCandidate("Олег", "QA", 1, "230000");

            long application1 = data.propose(vacancy1, candidate1);
            data.accept(application1, 1);
            long application2 = data.propose(vacancy2, candidate2);
            data.reject(application2, 2, "Не подходит");

            AnalyticsResponse recruiter = client.get("/api/analytics/summary", "recruiter", null)
                    .json(AnalyticsResponse.class);
            assertThat(recruiter.vacancies().open()).isEqualTo(2);
            assertThat(recruiter.vacancies().closed()).isZero();
            assertThat(recruiter.applications().accepted()).isEqualTo(1);
            assertThat(recruiter.applications().rejected()).isEqualTo(1);

            AnalyticsResponse company1 = client.get("/api/analytics/summary", "company", 1L)
                    .json(AnalyticsResponse.class);
            assertThat(company1.vacancies().open()).isEqualTo(1);
            assertThat(company1.applications().accepted()).isEqualTo(1);

            AnalyticsResponse company2 = client.get("/api/analytics/summary", "company", 2L)
                    .json(AnalyticsResponse.class);
            assertThat(company2.vacancies().open()).isEqualTo(1);
            assertThat(company2.applications().rejected()).isEqualTo(1);
        }
    }
}
```

**Файл:** `src/test/java/ru/bridge360/integration/PersistenceRestartTest.java`

```java
package ru.bridge360.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PersistenceRestartTest {

    @TempDir
    Path tempDir;

    @Test
    void keepsDataAfterRestart() {
        String dbUrl = "jdbc:h2:file:" + tempDir.resolve("bridge360").toAbsolutePath() + ";AUTO_SERVER=TRUE";
        long vacancyId;
        long applicationId;

        try (ApiTestServer server = ApiTestServer.start(dbUrl)) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);
            vacancyId = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long candidateId = data.createCandidate("Иван", "Java", 4, "180000");
            applicationId = data.propose(vacancyId, candidateId);
        }

        try (ApiTestServer server = ApiTestServer.start(dbUrl)) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            assertThat(client.get("/api/vacancies/" + vacancyId, "recruiter", null).status()).isEqualTo(200);
            assertThat(client.get("/api/vacancies/" + vacancyId + "/applications", "recruiter", null).status()).isEqualTo(200);
            assertThat(client.get("/api/applications/" + applicationId + "/history", "recruiter", null).status()).isEqualTo(200);
            assertThat(client.get("/api/analytics/summary", "recruiter", null).status()).isEqualTo(200);
        }
    }
}
```
### 11.4. CI, Docker и скрипты


**Файл:** `.github/workflows/ci.yml`

```yaml
name: Java CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
          cache: maven
      - run: mvn -B verify
```

**Файл:** `Dockerfile`

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/bridge360-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Файл:** `scripts/run.sh`

```bash
#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
mvn clean package
java -jar target/bridge360-1.0.0.jar
```

**Файл:** `scripts/reset-db.sh`

```bash
#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
rm -rf data
echo "Database removed. It will be recreated on the next start."
```

**Файл:** `scripts/demo.sh`

```bash
#!/usr/bin/env bash
set -euo pipefail

BASE_URL="http://localhost:8080"

json_id() {
  python3 -c 'import sys,json; print(json.load(sys.stdin)["id"])'
}

echo "== health =="
curl -s "$BASE_URL/health"
echo

echo "== create V1 =="
V1=$(curl -s -X POST "$BASE_URL/api/vacancies" \
  -H "Content-Type: application/json" \
  -H "X-Role: company" \
  -H "X-Company-Id: 1" \
  -d '{"title":"Java-разработчик","specialization":"Java","minExperienceYears":3,"salaryBudgetMax":200000}' | json_id)
echo "V1=$V1"

echo "== create V2 =="
V2=$(curl -s -X POST "$BASE_URL/api/vacancies" \
  -H "Content-Type: application/json" \
  -H "X-Role: company" \
  -H "X-Company-Id: 2" \
  -d '{"title":"QA-инженер","specialization":"QA","minExperienceYears":2,"salaryBudgetMax":150000}' | json_id)
echo "V2=$V2"

echo "== create K1, K2, K3 =="
K1=$(curl -s -X POST "$BASE_URL/api/candidates" \
  -H "Content-Type: application/json" \
  -H "X-Role: recruiter" \
  -d '{"name":"Иван","specialization":"Java","experienceYears":4,"salaryExpectation":180000}' | json_id)
K2=$(curl -s -X POST "$BASE_URL/api/candidates" \
  -H "Content-Type: application/json" \
  -H "X-Role: recruiter" \
  -d '{"name":"Анна","specialization":"Java","experienceYears":1,"salaryExpectation":190000}' | json_id)
K3=$(curl -s -X POST "$BASE_URL/api/candidates" \
  -H "Content-Type: application/json" \
  -H "X-Role: recruiter" \
  -d '{"name":"Олег","specialization":"QA","experienceYears":1,"salaryExpectation":230000}' | json_id)
echo "K1=$K1 K2=$K2 K3=$K3"

echo "== matches V1 =="
curl -s "$BASE_URL/api/vacancies/$V1/matches" -H "X-Role: recruiter"
echo

echo "== propose K1 =="
A1=$(curl -s -X POST "$BASE_URL/api/applications" \
  -H "Content-Type: application/json" \
  -H "X-Role: recruiter" \
  -d "{\"vacancyId\":$V1,\"candidateId\":$K1}" | json_id)
echo "A1=$A1"

echo "== accept =="
curl -s -X POST "$BASE_URL/api/applications/$A1/accept" \
  -H "X-Role: company" -H "X-Company-Id: 1"
echo

echo "== confirm offer =="
curl -s -X POST "$BASE_URL/api/applications/$A1/confirm-offer" \
  -H "X-Role: company" -H "X-Company-Id: 1"
echo

echo "== relocation =="
curl -s "$BASE_URL/api/applications/$A1/relocation" -H "X-Role: recruiter"
echo

echo "== start =="
curl -s -X POST "$BASE_URL/api/applications/$A1/start" -H "X-Role: recruiter"
echo

echo "== close vacancy =="
curl -s -X POST "$BASE_URL/api/vacancies/$V1/close" -H "X-Role: recruiter"
echo

echo "== history =="
curl -s "$BASE_URL/api/applications/$A1/history" -H "X-Role: recruiter"
echo

echo "== analytics =="
curl -s "$BASE_URL/api/analytics/summary" -H "X-Role: recruiter"
echo
```

**Файл:** `postman/Bridge360.postman_collection.json`

```json
{
  "info": {
    "name": "Bridge360",
    "description": "Bridge360 hiring service API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "variable": [
    {"key": "baseUrl", "value": "http://localhost:8080"},
    {"key": "companyId", "value": "1"}
  ],
  "item": [
    {
      "name": "Health",
      "request": {
        "method": "GET",
        "header": [],
        "url": "{{baseUrl}}/health"
      }
    },
    {
      "name": "Create vacancy",
      "request": {
        "method": "POST",
        "header": [
          {"key": "Content-Type", "value": "application/json"},
          {"key": "X-Role", "value": "company"},
          {"key": "X-Company-Id", "value": "{{companyId}}"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"title\":\"Java-разработчик\",\"specialization\":\"Java\",\"minExperienceYears\":3,\"salaryBudgetMax\":200000}"
        },
        "url": "{{baseUrl}}/api/vacancies"
      }
    },
    {
      "name": "Create candidate",
      "request": {
        "method": "POST",
        "header": [
          {"key": "Content-Type", "value": "application/json"},
          {"key": "X-Role", "value": "recruiter"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"name\":\"Иван\",\"specialization\":\"Java\",\"experienceYears\":4,\"salaryExpectation\":180000}"
        },
        "url": "{{baseUrl}}/api/candidates"
      }
    },
    {
      "name": "Matches",
      "request": {
        "method": "GET",
        "header": [
          {"key": "X-Role", "value": "recruiter"}
        ],
        "url": "{{baseUrl}}/api/vacancies/1/matches"
      }
    },
    {
      "name": "Analytics",
      "request": {
        "method": "GET",
        "header": [
          {"key": "X-Role", "value": "recruiter"}
        ],
        "url": "{{baseUrl}}/api/analytics/summary"
      }
    }
  ]
}
```

Проверка:

```bash
mvn test
chmod +x scripts/*.sh
rm -rf data
mvn -q -DskipTests package
java -jar target/bridge360-1.0.0.jar
# во втором терминале:
./scripts/demo.sh
```

Ожидаемо: `Tests run: 11, Failures: 0, Errors: 0, Skipped: 0`, демо проходит весь путь от вакансии до аналитики.

После мержа шага 8 основная часть готова. Дальше только багфиксы, документация и презентация.

## 12. Опциональные шаги

Дополнительные задания не дают баллов, но могут усилить демонстрацию. Полный код CSV-выгрузки и аналитики по вакансиям добавлен в раздел 18. Фронтенд остаётся отдельным опциональным треком и не входит в основной вариант.

## 13. Что делать при конфликтах

1. `git checkout main && git pull --rebase`.
2. `git checkout feature/<your-branch>`.
3. `git rebase main`.
4. Если конфликт в чужом файле, не правьте его самостоятельно: напишите владельцу файла.
5. После разрешения конфликта: `mvn test`, `git rebase --continue`, `git push --force-with-lease`.

Правило: `main` всегда зелёная. Если CI упал, команда сначала чинит `main`, потом продолжает фичи.

## 14. Документация проекта

Создайте эти файлы в ветке `feature/07-tests-docs-demo`. Они закрывают критерий документации и воспроизводимости.


**Файл:** `README.md`

```markdown
# Bridge360 hiring service

Backend-сервис для хакатона Bridge360: вакансии, кандидаты, подбор, согласование, офер, релокация и аналитика.

Проект сделан на чистой Java 17 без Spring Framework, Spring Boot, Quarkus, Micronaut и аналогичных серверных фреймворков. Это требование технического задания кейса.

## Стек

- Java 17
- Maven
- JDK com.sun.net.httpserver.HttpServer
- Jackson
- JDBC + HikariCP
- H2 в файловом режиме
- JUnit 5 + AssertJ
- SLF4J + Logback

## Требования

- JDK 17+
- Maven 3.9+

## Запуск

~~~bash
mvn clean package
java -jar target/bridge360-1.0.0.jar
~~~

Сервис поднимется на http://localhost:8080.

Проверка:

~~~bash
curl http://localhost:8080/health
~~~

Ожидаемый ответ:

~~~json
{"status":"ok"}
~~~

База данных хранится в файле ./data/bridge360.mv.db. Чтобы начать с чистой базы, удалите папку data:

~~~bash
rm -rf data
~~~

## Тестовые компании

При первом запуске создаются две компании:

| ID | Название |
|---|---|
| 1 | Компания Альфа |
| 2 | Компания Бета |

Компании создаются seed-скриптом src/main/resources/db/seed.sql. Отдельного API создания компаний нет, как и требуется в задании.

## Роли

Полноценная аутентификация не требуется. Роль и компания передаются заголовками:

- X-Role: recruiter
- X-Role: company + X-Company-Id: 1

Пример:

~~~bash
curl http://localhost:8080/api/vacancies \
  -H "X-Role: company" \
  -H "X-Company-Id: 1"
~~~

## API

Полное описание: docs/api.md.

Основные операции:

- создание и просмотр вакансий;
- создание и просмотр кандидатов;
- подбор по специализации, опыту и зарплатным ожиданиям;
- предложение кандидатуры, принятие и отклонение;
- подтверждение офера и создание чек-листа релокации;
- фиксация выхода на работу и закрытие вакансии;
- история решений;
- сводная аналитика.

## Демонстрация

~~~bash
chmod +x scripts/*.sh
./scripts/demo.sh
~~~

Скрипт создаёт тестовые данные и проходит путь от вакансии до аналитики. Для demo.sh нужен python3 или замените json_id на jq -r '.id'.

## Тесты

~~~bash
mvn test
~~~

Покрыто:

- расчёт matching по трём критериям;
- статусные переходы;
- создание вакансий и кандидатов;
- предложение, принятие, отклонение;
- подтверждение офера и чек-лист;
- выход на работу и закрытие вакансии;
- разграничение доступа;
- аналитика;
- сохранность данных после перезапуска.

## Документация

- docs/architecture.md - архитектура и слои;
- docs/database.md - схема БД;
- docs/api.md - API и примеры;
- docs/test-scenarios.md - проверочные сценарии;
- docs/test-results.md - результаты тестов;
- docs/demo.md - сценарий демонстрации;
- docs/adr - архитектурные решения.

## Ограничения

- Аутентификация имитируется заголовками, это учебный прототип.
- База данных H2 файловая, без отдельного сервера СУБД.
- Пользовательский интерфейс не требуется и не входит в основной вариант.
- Дополнительные задания CSV и аналитика по вакансиям не реализованы, потому что не дают баллов и не заменяют обязательные требования.
```

**Файл:** `docs/api.md`

```markdown
# API Bridge360

Базовый URL: http://localhost:8080.

## Заголовки

| Заголовок | Обязательность | Значение |
|---|---|---|
| X-Role | Всегда | recruiter или company |
| X-Company-Id | Для роли company | ID существующей компании, например 1 |
| Content-Type | Для запросов с телом | application/json |

Ошибки возвращаются в формате:

~~~json
{
  "code": "CONFLICT",
  "message": "Vacancy is closed",
  "details": null
}
~~~

Коды: 400 - некорректный ввод, 403 - нет прав, 404 - объект не найден, 409 - конфликт статуса или повторная операция.

## Операции

| Метод | Путь | Роль | Назначение |
|---|---|---|---|
| GET | /health | публичный | Проверка живости |
| POST | /api/vacancies | company | Создать вакансию |
| GET | /api/vacancies | company, recruiter | Список доступных вакансий |
| GET | /api/vacancies/{id} | company, recruiter | Карточка вакансии |
| POST | /api/vacancies/{id}/close | recruiter | Закрыть вакансию |
| POST | /api/candidates | recruiter | Создать кандидата |
| GET | /api/candidates/{id} | recruiter, company | Карточка кандидата |
| GET | /api/vacancies/{id}/matches | recruiter | Подбор по вакансии |
| POST | /api/applications | recruiter | Предложить кандидата |
| GET | /api/vacancies/{id}/applications | company, recruiter | Кандидатуры по вакансии |
| POST | /api/applications/{id}/accept | company | Принять предложение |
| POST | /api/applications/{id}/reject | company | Отклонить предложение |
| POST | /api/applications/{id}/confirm-offer | company | Подтвердить офер |
| POST | /api/applications/{id}/start | recruiter | Зафиксировать выход |
| GET | /api/applications/{id}/history | company, recruiter | История решений |
| GET | /api/applications/{id}/relocation | recruiter | Чек-лист релокации |
| PATCH | /api/relocation-items/{id} | recruiter | Отметить пункт чек-листа |
| GET | /api/analytics/summary | company, recruiter | Сводная аналитика |

## Примеры

### Создать вакансию

~~~bash
curl -X POST http://localhost:8080/api/vacancies \
  -H "Content-Type: application/json" \
  -H "X-Role: company" \
  -H "X-Company-Id: 1" \
  -d '{"title":"Java-разработчик","specialization":"Java","minExperienceYears":3,"salaryBudgetMax":200000}'
~~~

Ответ 201:

~~~json
{"id":1,"companyId":1,"title":"Java-разработчик","specialization":"Java","minExperienceYears":3,"salaryBudgetMax":200000,"status":"open"}
~~~

### Создать кандидата

~~~bash
curl -X POST http://localhost:8080/api/candidates \
  -H "Content-Type: application/json" \
  -H "X-Role: recruiter" \
  -d '{"name":"Иван","specialization":"Java","experienceYears":4,"salaryExpectation":180000}'
~~~

### Получить подбор

~~~bash
curl http://localhost:8080/api/vacancies/1/matches \
  -H "X-Role: recruiter"
~~~

Ответ содержит массив кандидатов с score от 0 до 3 и criteria с объяснением по каждому критерию.

### Предложить кандидата

~~~bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -H "X-Role: recruiter" \
  -d '{"vacancyId":1,"candidateId":1}'
~~~

### Принять предложение

~~~bash
curl -X POST http://localhost:8080/api/applications/1/accept \
  -H "X-Role: company" \
  -H "X-Company-Id: 1"
~~~

### Отклонить предложение

~~~bash
curl -X POST http://localhost:8080/api/applications/1/reject \
  -H "Content-Type: application/json" \
  -H "X-Role: company" \
  -H "X-Company-Id: 1" \
  -d '{"reason":"Не подходит по опыту"}'
~~~

### Подтвердить офер

~~~bash
curl -X POST http://localhost:8080/api/applications/1/confirm-offer \
  -H "X-Role: company" \
  -H "X-Company-Id: 1"
~~~

При успехе создаются четыре пункта чек-листа. Повторный запрос возвращает 409 и не создаёт дубликаты.

### Чек-лист

~~~bash
curl http://localhost:8080/api/applications/1/relocation \
  -H "X-Role: recruiter"

curl -X PATCH http://localhost:8080/api/relocation-items/1 \
  -H "Content-Type: application/json" \
  -H "X-Role: recruiter" \
  -d '{"completed":true}'
~~~

### Выход на работу и закрытие вакансии

~~~bash
curl -X POST http://localhost:8080/api/applications/1/start \
  -H "X-Role: recruiter"

curl -X POST http://localhost:8080/api/vacancies/1/close \
  -H "X-Role: recruiter"
~~~

### История и аналитика

~~~bash
curl http://localhost:8080/api/applications/1/history \
  -H "X-Role: recruiter"

curl http://localhost:8080/api/analytics/summary \
  -H "X-Role: recruiter"
~~~
```

**Файл:** `docs/architecture.md`

```markdown
# Архитектура Bridge360

## 1. Общая схема

~~~text
HTTP-клиент
    |
    v
HttpServer (JDK)
    |
    v
Router -> Handler -> Service -> Repository -> JDBC -> H2
~~~

Приложение - модульный монолит. Микросервисы здесь не нужны: один домен, одна база, две роли.

## 2. Слои

| Слой | Пакет | Ответственность |
|---|---|---|
| HTTP | http | Сервер, роутер, запрос, ответ, JSON, ошибки |
| API | api | Обработчики маршрутов, разбор path/body |
| Service | service | Бизнес-правила, проверки, транзакции |
| Repository | repository | JDBC, SQL, маппинг строк |
| Domain | domain | Записи предметной области и enum-статусы |
| DTO | dto | Запросы и ответы API |
| DB | db | DataSource, транзакции, инициализация схемы |
| Module | module | Регистрация маршрутов фичи |

Правила:

- handler не содержит SQL и бизнес-логики;
- service не знает про HttpExchange;
- repository не знает про HTTP;
- доменные записи неизменяемые, статусы меняются через новый экземпляр;
- все изменения статусов идут через транзакции.

## 3. Почему без фреймворка

Техническое задание кейса запрещает Spring Framework, Spring Boot, Quarkus, Micronaut и аналогичные решения. Поэтому используется:

- JDK com.sun.net.httpserver.HttpServer как HTTP-сервер;
- собственный Router на ~100 строк;
- Jackson для JSON;
- JDBC + HikariCP для базы;
- ручной AppContext вместо DI-контейнера.

Это не нарушает запрет: HttpServer - часть JDK, остальное - специализированные библиотеки, разрешённые ТЗ.

## 4. Модули

Каждая фича регистрирует маршруты сама:

~~~java
public interface Module {
    void register(Router router, AppContext context);
}
~~~

App только собирает список модулей. Поэтому команда может работать параллельно: каждый меняет свой модуль, а не общий App.java.

## 5. Транзакции

TransactionTemplate открывает соединение, отключает autocommit, выполняет работу и делает commit или rollback.

Критичные транзакции:

- создание кандидатуры + запись истории;
- смена статуса + запись истории;
- подтверждение офера + создание четырёх пунктов чек-листа.

## 6. Ошибки

ApiException и подклассы:

- BadRequestException - 400;
- ForbiddenException - 403;
- NotFoundException - 404;
- ConflictException - 409.

ErrorHandler перехватывает исключения и возвращает JSON с code и message. Необработанные ошибки дают 500 и логируются.

## 7. Данные

H2 в файловом режиме. Схема создаётся SchemaInitializer из db/schema.sql, тестовые компании - из db/seed.sql.

Ограничения:

- уникальная пара vacancy_id + candidate_id;
- уникальная пара application_id + item_name для чек-листа;
- внешние ключи;
- CHECK на опыт, зарплату и статусы;
- индексы по внешним ключам и статусам.

## 8. Решения

- ADR 0001: no framework
- ADR 0002: header roles
- ADR 0003: JDBC transactions
- ADR 0004: H2 file
```

**Файл:** `docs/database.md`

```markdown
# Модель данных

~~~mermaid
erDiagram
    COMPANIES ||--o{ VACANCIES : company_id
    VACANCIES ||--o{ APPLICATIONS : vacancy_id
    CANDIDATES ||--o{ APPLICATIONS : candidate_id
    APPLICATIONS ||--o{ APPLICATION_HISTORY : application_id
    APPLICATIONS ||--o{ RELOCATION_ITEMS : application_id

    COMPANIES {
        bigint id PK
        varchar name UK
    }
    VACANCIES {
        bigint id PK
        bigint company_id FK
        varchar title
        varchar specialization
        int min_experience_years
        decimal salary_budget_max
        varchar status
        timestamp created_at
        timestamp updated_at
    }
    CANDIDATES {
        bigint id PK
        varchar name
        varchar specialization
        int experience_years
        decimal salary_expectation
        timestamp created_at
    }
    APPLICATIONS {
        bigint id PK
        bigint vacancy_id FK
        bigint candidate_id FK
        varchar status
        timestamp created_at
        timestamp updated_at
    }
    APPLICATION_HISTORY {
        bigint id PK
        bigint application_id FK
        varchar from_status
        varchar to_status
        varchar role
        varchar reason
        timestamp created_at
    }
    RELOCATION_ITEMS {
        bigint id PK
        bigint application_id FK
        varchar item_name
        boolean completed
        timestamp completed_at
    }
~~~

## Ограничения

- companies.name уникально.
- applications(vacancy_id, candidate_id) уникально: повторное предложение пары невозможно.
- relocation_items(application_id, item_name) уникально: повторное подтверждение офера не создаёт дубликаты.
- vacancies.salary_budget_max > 0.
- vacancies.min_experience_years >= 0.
- candidates.salary_expectation > 0.
- candidates.experience_years >= 0.
- Статусы ограничены CHECK-констрейнтами.

## Индексы

- idx_vacancies_company - вакансии компании.
- idx_vacancies_status - аналитика по статусам.
- idx_applications_vacancy - кандидатуры вакансии.
- idx_applications_candidate - видимость кандидата.
- idx_applications_status - аналитика.
- idx_history_application - история по кандидатуре.
- idx_relocation_application - чек-лист по кандидатуре.

## Сохранность

H2 работает в файловом режиме jdbc:h2:file:./data/bridge360;AUTO_SERVER=TRUE. После перезапуска данные, история и чек-листы остаются на диске. Для чистой базы удалите папку data.
```

**Файл:** `docs/test-scenarios.md`

```markdown
# Проверочные сценарии

| № | Сценарий | Где проверяется |
|---|---|---|
| 1 | Создание вакансии и кандидата | ApplicationFlowApiTest, MatchingApiTest |
| 2 | Подбор по V1 и V2, порядок и баллы | MatchingApiTest, MatchingServiceTest |
| 3 | Предложение кандидатуры | ApplicationFlowApiTest |
| 4 | Отклонение с причиной | ApplicationFlowApiTest |
| 5 | Недопустимый переход | ApplicationFlowApiTest, ApplicationStatusTest |
| 6 | Принятие и подтверждение офера, чек-лист | ApplicationFlowApiTest |
| 7 | Повторная отметка чек-листа | ApplicationFlowApiTest |
| 8 | Выход на работу и закрытие вакансии | ApplicationFlowApiTest |
| 9 | Раннее закрытие вакансии | ApplicationFlowApiTest |
| 10 | Доступ другой компании | AccessControlApiTest |
| 11 | Ошибочные и повторные запросы | ApplicationFlowApiTest, AccessControlApiTest |
| 12 | Аналитика и сохранность после перезапуска | AnalyticsApiTest, PersistenceRestartTest |

## Ожидаемые баллы matching

Для V1 (Java, опыт от 3, бюджет 200000):

- K1 Иван, Java, 4 года, 180000 - 3;
- K2 Анна, Java, 1 год, 190000 - 2;
- K3 Олег, QA, 1 год, 230000 - 0.

Порядок: K1, K2, K3.

Для V2 (QA, опыт от 2, бюджет 150000):

- K1 - 1;
- K3 - 1;
- K2 - 0.

Порядок при равных баллах: K1, K3, K2 (по возрастанию candidate_id).
```

**Файл:** `docs/test-results.md`

```markdown
# Результаты тестирования

Команда:

~~~bash
mvn test
~~~

Результат:

~~~text
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
~~~

Покрытые классы:

- MatchingServiceTest - 3 теста;
- ApplicationStatusTest - 1 тест;
- MatchingApiTest - 1 тест;
- ApplicationFlowApiTest - 3 теста;
- AccessControlApiTest - 1 тест;
- AnalyticsApiTest - 1 тест;
- PersistenceRestartTest - 1 тест.

Ограничения:

- тесты используют H2 in-memory, кроме PersistenceRestartTest, который проверяет файловую БД;
- внешние системы не используются;
- проверка через curl/Postman описана в docs/api.md и scripts/demo.sh.
```

**Файл:** `docs/demo.md`

```markdown
# Демонстрация на 5 минут

1. Запустить сервис:

~~~bash
mvn clean package
java -jar target/bridge360-1.0.0.jar
~~~

2. Во втором терминале выполнить:

~~~bash
./scripts/demo.sh
~~~

3. Что показывает скрипт:

- создание вакансии V1 для компании C1;
- создание кандидатов K1, K2, K3;
- подбор по V1 с баллами 3, 2, 0 и объяснениями;
- предложение K1;
- принятие предложения компанией C1;
- подтверждение офера и создание четырёх пунктов чек-листа;
- отметку пункта чек-листа;
- фиксацию выхода на работу;
- закрытие вакансии;
- историю решений;
- сводную аналитику.

4. Резервный вариант, если скрипт не запускается: выполнить команды из docs/api.md вручную через curl или Postman.

5. На защите показать:

- GET /health;
- GET /api/vacancies/1/matches с объяснениями;
- GET /api/applications/1/history;
- GET /api/analytics/summary.
```

**Файл:** `docs/adr/0001-no-framework.md`

```markdown
# ADR 0001: отказ от серверных фреймворков

## Контекст

Техническое задание кейса Bridge360 запрещает комплексные серверные фреймворки, включая Spring Framework, Spring Boot, Quarkus, Micronaut и аналогичные решения.

## Решение

Использовать только разрешённые библиотеки и стандартные средства JDK:

- com.sun.net.httpserver.HttpServer - HTTP-сервер;
- Jackson - JSON;
- HikariCP - пул соединений;
- JDBC - доступ к данным;
- H2 - реляционная БД;
- JUnit 5 и AssertJ - тесты.

Собственный код: роутер, AppContext, транзакционный шаблон, обработчик ошибок.

## Последствия

Плюсы:

- соблюдение технических ограничений;
- прозрачный контроль над HTTP и транзакциями;
- мало зависимостей;
- легко объяснить на защите.

Минусы:

- больше собственного кода, чем со Spring Boot;
- нет готового DI, валидации и Actuator;
- нужно самостоятельно документировать API.
```

**Файл:** `docs/adr/0002-header-roles.md`

```markdown
# ADR 0002: роли через заголовки

## Контекст

В ТЗ сказано, что полноценная аутентификация не требуется. Роли и принадлежность компании можно имитировать для проверки API.

## Решение

Передавать роль и компанию заголовками:

- X-Role: recruiter;
- X-Role: company + X-Company-Id: 1.

Проверка прав выполняется в сервисном слое через AccessGuard, а не только на уровне маршрута.

## Последствия

Плюсы:

- не тратим время на JWT, пароли и регистрацию;
- проверяющий может быстро переключать роли;
- все правила доступа всё равно проверяются.

Минусы:

- это не безопасность, а имитация;
- нельзя использовать в production без замены на реальную аутентификацию.
```

**Файл:** `docs/adr/0003-jdbc-transactions.md`

```markdown
# ADR 0003: JDBC и явные транзакции

## Контекст

Нужно обеспечить согласованность статусов, истории и чек-листа. ORM разрешён, но для небольшого сервиса важнее прозрачность.

## Решение

Использовать JDBC + HikariCP и собственный TransactionTemplate.

Критичные операции выполняются в одной транзакции:

- создание кандидатуры + история;
- смена статуса + история;
- подтверждение офера + четыре пункта чек-листа.

## Последствия

Плюсы:

- видно, где начинается и заканчивается транзакция;
- легко проверить SQL и ограничения;
- нет магии lazy loading.

Минусы:

- больше ручного маппинга;
- нужно писать SQL самостоятельно.
```

**Файл:** `docs/adr/0004-h2-file.md`

```markdown
# ADR 0004: H2 в файловом режиме

## Контекст

ТЗ требует реляционную БД и сохранность данных после перезапуска. Проверяющий должен запустить сервис без сложной инфраструктуры.

## Решение

Использовать H2 в файловом режиме:

~~~text
jdbc:h2:file:./data/bridge360;AUTO_SERVER=TRUE
~~~

## Последствия

Плюсы:

- не нужен Docker и отдельный сервер БД;
- данные сохраняются на диске;
- проверка занимает одну команду.

Минусы:

- это не production-СУБД;
- при больших нагрузках нужен PostgreSQL.
```

## 14.1. Сроки и порядок сдачи

| Дата | Что происходит |
|---|---|
| До 8 декабря | Команда 4-6 человек, тимлид, регистрация в таблице |
| 8 декабря | Открытие хакатона, подробные ТЗ, старт разработки |
| 9-14 декабря | Разработка решения |
| 15-16 декабря | Промежуточные встречи с менторами |
| 17-21 декабря | Доработка, тестирование, документация, презентация |
| 22-24 декабря | Финальные защиты перед заказчиками |
| До 27 декабря 23:59 MSK | Сдача Key Project на платформе. Каждый участник отправляет работу, проверяется кабинет тимлида |

Оценка: 60 баллов за итоговую работу и 40 за защиту. Итоговая работа: 15 за требования, 15 за корректность, 15 за техническую реализацию, 10 за тестирование, 5 за документацию. Дополнительные задания баллов не дают.

### 14.2. Защита и итоговый отчёт

- Презентация: 10-15 слайдов без титульного.
- Выступление: 7 минут, вопросы: 7 минут.
- Слайды: задача заказчика, роли, архитектура, модель данных, статусная машина, пример matching, демонстрация, тесты, ограничения, вклад команды.
- Итоговый отчёт: номер команды, ФИО тимлида, состав участников, краткое описание решения, ссылки на репозиторий, README, API, архитектуру, тесты и примеры запросов.
- Каждый участник отправляет работу в своём личном кабинете, проверяется кабинет тимлида.
- Оценка общая для команды: 60 баллов за итоговую работу и 40 за защиту.

## 15. Финальный чек-лист

### Обязательные операции

- [ ] Создать вакансию.
- [ ] Получить список вакансий и карточку.
- [ ] Создать кандидата.
- [ ] Получить карточку кандидата.
- [ ] Получить результаты подбора.
- [ ] Предложить кандидатуру.
- [ ] Принять или отклонить предложение.
- [ ] Подтвердить офер.
- [ ] Просмотреть чек-лист и отметить пункт.
- [ ] Зафиксировать выход на работу.
- [ ] Закрыть вакансию.
- [ ] Получить историю решений.
- [ ] Получить сводную аналитику.

### Проверочные сценарии

- [ ] Создание вакансии и кандидата.
- [ ] Подбор V1 и V2, баллы и порядок.
- [ ] Предложение кандидатуры.
- [ ] Отклонение с причиной.
- [ ] Недопустимый переход.
- [ ] Принятие и подтверждение офера, четыре пункта чек-листа.
- [ ] Повторная отметка чек-листа без дубликата.
- [ ] Выход на работу и закрытие вакансии.
- [ ] Раннее закрытие вакансии отклоняется.
- [ ] Доступ другой компании запрещён.
- [ ] Ошибочные и повторные запросы не меняют данные.
- [ ] Аналитика и сохранность после перезапуска.

### Бонусные задания (необязательно)

- [ ] CSV-выгрузка кандидатур по вакансии.
- [ ] Аналитика по количеству предложений на вакансию.

### Материалы для сдачи

- [ ] Ссылка на репозиторий доступна проверяющему.
- [ ] README с запуском и тестовыми данными.
- [ ] docs/api.md с маршрутами и примерами.
- [ ] docs/architecture.md и docs/database.md.
- [ ] Результаты тестов и инструкция по воспроизведению.
- [ ] Примеры HTTP-запросов и ответов.
- [ ] Каждый участник отправил работу в личном кабинете.
- [ ] В отчёте указаны номер команды и ФИО тимлида.

### Защита

- [ ] 7 минут выступления, 7 минут вопросов.
- [ ] Слайды: задача, функции, архитектура, модель данных, демо, тесты, ограничения.
- [ ] Резервное видео или запись экрана.
- [ ] Все ключевые сценарии проверены на чистой базе.

## 16. Что не делать

- Не добавлять Spring, Quarkus, Micronaut, Javalin, Spark, Vert.x, Helidon, Dropwizard.
- Не тратить время на CSV и аналитику по вакансиям, пока не закрыты обязательные операции.
- Не делать фронтенд обязательным для запуска.
- Не переоценивать в презентации: говорить только о том, что реально работает.
- Не пушить напрямую в main.

## 17. Итог

После шага 8 у вас есть рабочий Java-сервис без запрещённых фреймворков, с 13 обязательными операциями, 12 проверочными сценариями, 11 основными автотестами (13 с бонусом), документацией и демо. Этого достаточно для максимальной оценки за реализацию. Фронтенд и дополнительные задания можно делать только после этого и только если останется время.
## 18. Бонус: дополнительные задания

Эти задания **не дают баллов** по ТЗ. Максимальную оценку можно получить без них. Но если основная часть уже готова, они усиливают демонстрацию и показывают, что команда закрыла и необязательные возможности.

**Ветка:** `feature/08-csv-analytics`

**PR:** `[08] Optional CSV and per-vacancy analytics`

**Коммит:** `feat: add optional CSV and per-vacancy analytics`

Что добавляется:

- `GET /api/vacancies/{id}/applications.csv` - CSV со списком кандидатур и статусов;
- `GET /api/analytics/vacancies` - количество предложений по каждой вакансии.

Доступ:

- CSV: рекрутер или компания-владелец вакансии;
- аналитика по вакансиям: рекрутер видит всё, компания - только свои вакансии.

### 18.1. CSV-выгрузка


**Файл:** `src/main/java/ru/bridge360/repository/ApplicationRepository.java` (добавьте эти методы перед private Application map)

```java
    public List<VacancyProposalCount> countProposalsByVacancy() {
        String sql = """
                SELECT v.id AS vacancy_id, v.title, COUNT(a.id) AS proposals
                FROM vacancies v
                LEFT JOIN applications a ON a.vacancy_id = v.id
                GROUP BY v.id, v.title
                ORDER BY v.id
                """;
        return readProposalCounts(sql, null);
    }

    public List<VacancyProposalCount> countProposalsByVacancyAndCompany(long companyId) {
        String sql = """
                SELECT v.id AS vacancy_id, v.title, COUNT(a.id) AS proposals
                FROM vacancies v
                LEFT JOIN applications a ON a.vacancy_id = v.id
                WHERE v.company_id = ?
                GROUP BY v.id, v.title
                ORDER BY v.id
                """;
        return readProposalCounts(sql, companyId);
    }

    private List<VacancyProposalCount> readProposalCounts(String sql, Long companyId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (companyId != null) {
                statement.setLong(1, companyId);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                List<VacancyProposalCount> result = new ArrayList<>();
                while (resultSet.next()) {
                    result.add(new VacancyProposalCount(
                            resultSet.getLong("vacancy_id"),
                            resultSet.getString("title"),
                            resultSet.getLong("proposals")));
                }
                return result;
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Cannot count proposals by vacancy", exception);
        }
    }

    public record VacancyProposalCount(long vacancyId, String title, long proposals) {
    }
```

**Файл:** `src/main/java/ru/bridge360/service/ApplicationService.java` (добавьте эти методы перед private Application findApplicationForUpdate)

```java
    public String csv(RequestContext context, long vacancyId) {
        List<ApplicationListItem> items = listByVacancy(context, vacancyId);
        StringBuilder csv = new StringBuilder();
        csv.append("application_id,candidate_id,candidate_name,specialization,experience_years,salary_expectation,status\n");
        for (ApplicationListItem item : items) {
            csv.append(item.applicationId()).append(',')
                    .append(item.candidateId()).append(',')
                    .append(csvEscape(item.candidateName())).append(',')
                    .append(csvEscape(item.specialization())).append(',')
                    .append(item.experienceYears()).append(',')
                    .append(item.salaryExpectation()).append(',')
                    .append(item.status()).append('\n');
        }
        return csv.toString();
    }

    private static String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
```

**Файл:** `src/main/java/ru/bridge360/api/ApplicationHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.common.validation.Validator;
import ru.bridge360.dto.ApplicationDtos.CreateApplicationRequest;
import ru.bridge360.dto.ApplicationDtos.RejectRequest;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.ApplicationService;

public final class ApplicationHandler {

    private final ApplicationService applicationService;

    public ApplicationHandler(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    public Response propose(Request request) {
        return Response.json(201, applicationService.propose(request.context(), request.body(CreateApplicationRequest.class)));
    }

    public Response listByVacancy(Request request) {
        long vacancyId = Validator.parseId(request.pathParam("id"), "vacancyId");
        return Response.json(200, applicationService.listByVacancy(request.context(), vacancyId));
    }

    public Response csv(Request request) {
        long vacancyId = Validator.parseId(request.pathParam("id"), "vacancyId");
        return Response.text(200, applicationService.csv(request.context(), vacancyId), "text/csv; charset=UTF-8");
    }

    public Response accept(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.accept(request.context(), id));
    }

    public Response reject(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.reject(request.context(), id, request.body(RejectRequest.class)));
    }

    public Response confirmOffer(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.confirmOffer(request.context(), id));
    }

    public Response start(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.start(request.context(), id));
    }

    public Response history(Request request) {
        long id = Validator.parseId(request.pathParam("id"), "applicationId");
        return Response.json(200, applicationService.history(request.context(), id));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/ApplicationModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.ApplicationHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.CandidateRepository;
import ru.bridge360.repository.HistoryRepository;
import ru.bridge360.repository.RelocationRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.ApplicationService;

public final class ApplicationModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        ApplicationService service = new ApplicationService(
                applicationRepository,
                new VacancyRepository(context.dataSource()),
                new CandidateRepository(context.dataSource()),
                new HistoryRepository(context.dataSource()),
                new RelocationRepository(context.dataSource()),
                context.transactionTemplate());
        ApplicationHandler handler = new ApplicationHandler(service);

        router.add("POST", "/api/applications", handler::propose);
        router.add("GET", "/api/vacancies/{id}/applications", handler::listByVacancy);
        router.add("GET", "/api/vacancies/{id}/applications.csv", handler::csv);
        router.add("POST", "/api/applications/{id}/accept", handler::accept);
        router.add("POST", "/api/applications/{id}/reject", handler::reject);
        router.add("POST", "/api/applications/{id}/confirm-offer", handler::confirmOffer);
        router.add("POST", "/api/applications/{id}/start", handler::start);
        router.add("GET", "/api/applications/{id}/history", handler::history);
    }
}
```
### 18.2. Аналитика по вакансиям


**Файл:** `src/main/java/ru/bridge360/service/AnalyticsService.java`

```java
package ru.bridge360.service;

import ru.bridge360.domain.ApplicationStatus;
import ru.bridge360.domain.Role;
import ru.bridge360.domain.VacancyStatus;
import ru.bridge360.dto.AnalyticsDtos.AnalyticsResponse;
import ru.bridge360.dto.AnalyticsDtos.ApplicationCounts;
import ru.bridge360.dto.AnalyticsDtos.VacancyAnalyticsResponse;
import ru.bridge360.dto.AnalyticsDtos.VacancyCounts;
import ru.bridge360.http.RequestContext;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.VacancyRepository;

import java.util.List;

public final class AnalyticsService {

    private final VacancyRepository vacancyRepository;
    private final ApplicationRepository applicationRepository;

    public AnalyticsService(VacancyRepository vacancyRepository, ApplicationRepository applicationRepository) {
        this.vacancyRepository = vacancyRepository;
        this.applicationRepository = applicationRepository;
    }

    public AnalyticsResponse summary(RequestContext context) {
        if (context.role() == Role.COMPANY) {
            return new AnalyticsResponse(
                    new VacancyCounts(
                            vacancyRepository.countByStatusAndCompany(VacancyStatus.OPEN, context.companyId()),
                            vacancyRepository.countByStatusAndCompany(VacancyStatus.CLOSED, context.companyId())),
                    new ApplicationCounts(
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.PROPOSED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.ACCEPTED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.REJECTED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.OFFER_CONFIRMED, context.companyId()),
                            applicationRepository.countByStatusAndCompany(ApplicationStatus.STARTED, context.companyId())));
        }
        AccessGuard.requireRecruiter(context);
        return new AnalyticsResponse(
                new VacancyCounts(
                        vacancyRepository.countByStatus(VacancyStatus.OPEN),
                        vacancyRepository.countByStatus(VacancyStatus.CLOSED)),
                new ApplicationCounts(
                        applicationRepository.countByStatus(ApplicationStatus.PROPOSED),
                        applicationRepository.countByStatus(ApplicationStatus.ACCEPTED),
                        applicationRepository.countByStatus(ApplicationStatus.REJECTED),
                        applicationRepository.countByStatus(ApplicationStatus.OFFER_CONFIRMED),
                        applicationRepository.countByStatus(ApplicationStatus.STARTED)));
    }

    public List<VacancyAnalyticsResponse> perVacancy(RequestContext context) {
        List<ApplicationRepository.VacancyProposalCount> rows;
        if (context.role() == Role.COMPANY) {
            rows = applicationRepository.countProposalsByVacancyAndCompany(context.companyId());
        } else {
            AccessGuard.requireRecruiter(context);
            rows = applicationRepository.countProposalsByVacancy();
        }
        return rows.stream()
                .map(row -> new VacancyAnalyticsResponse(row.vacancyId(), row.title(), row.proposals()))
                .toList();
    }
}
```

**Файл:** `src/main/java/ru/bridge360/api/AnalyticsHandler.java`

```java
package ru.bridge360.api;

import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.AnalyticsService;

public final class AnalyticsHandler {

    private final AnalyticsService analyticsService;

    public AnalyticsHandler(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    public Response summary(Request request) {
        return Response.json(200, analyticsService.summary(request.context()));
    }

    public Response perVacancy(Request request) {
        return Response.json(200, analyticsService.perVacancy(request.context()));
    }
}
```

**Файл:** `src/main/java/ru/bridge360/module/AnalyticsModule.java`

```java
package ru.bridge360.module;

import ru.bridge360.api.AnalyticsHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.VacancyRepository;
import ru.bridge360.service.AnalyticsService;

public final class AnalyticsModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        AnalyticsService service = new AnalyticsService(
                new VacancyRepository(context.dataSource()),
                new ApplicationRepository(context.dataSource()));
        AnalyticsHandler handler = new AnalyticsHandler(service);

        router.add("GET", "/api/analytics/summary", handler::summary);
        router.add("GET", "/api/analytics/vacancies", handler::perVacancy);
    }
}
```
### 18.3. Тесты бонуса


**Файл:** `src/test/java/ru/bridge360/integration/CsvExportApiTest.java`

```java
package ru.bridge360.integration;

import org.junit.jupiter.api.Test;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class CsvExportApiTest {

    @Test
    void exportsApplicationsAsCsvForAllowedRoles() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long vacancyId = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long candidateId = data.createCandidate("Иван", "Java", 4, "180000");
            data.propose(vacancyId, candidateId);

            HttpClientHelper.HttpResult recruiter = client.get(
                    "/api/vacancies/" + vacancyId + "/applications.csv", "recruiter", null);
            assertThat(recruiter.status()).isEqualTo(200);
            assertThat(recruiter.body()).contains("application_id,candidate_id,candidate_name");
            assertThat(recruiter.body()).contains("Иван");
            assertThat(recruiter.body()).contains("proposed");

            assertThat(client.get("/api/vacancies/" + vacancyId + "/applications.csv", "company", 1L).status())
                    .isEqualTo(200);
            assertThat(client.get("/api/vacancies/" + vacancyId + "/applications.csv", "company", 2L).status())
                    .isEqualTo(403);
        }
    }
}
```

**Файл:** `src/test/java/ru/bridge360/integration/PerVacancyAnalyticsApiTest.java`

```java
package ru.bridge360.integration;

import org.junit.jupiter.api.Test;
import ru.bridge360.dto.AnalyticsDtos.VacancyAnalyticsResponse;
import ru.bridge360.support.HttpClientHelper;
import ru.bridge360.support.TestData;

import static org.assertj.core.api.Assertions.assertThat;

class PerVacancyAnalyticsApiTest {

    @Test
    void returnsProposalCountsPerVacancy() {
        try (ApiTestServer server = ApiTestServer.start()) {
            HttpClientHelper client = new HttpClientHelper(server.baseUrl());
            TestData data = new TestData(client);

            long v1 = data.createVacancy(1, "Java-разработчик", "Java", 3, "200000");
            long v2 = data.createVacancy(2, "QA-инженер", "QA", 2, "150000");
            long k1 = data.createCandidate("Иван", "Java", 4, "180000");
            long k2 = data.createCandidate("Олег", "QA", 1, "230000");
            data.propose(v1, k1);
            data.propose(v2, k2);

            HttpClientHelper.HttpResult recruiter = client.get("/api/analytics/vacancies", "recruiter", null);
            assertThat(recruiter.status()).isEqualTo(200);
            VacancyAnalyticsResponse[] rows = recruiter.json(VacancyAnalyticsResponse[].class);
            assertThat(rows).hasSize(2);
            assertThat(rows[0].vacancyId()).isEqualTo(v1);
            assertThat(rows[0].proposals()).isEqualTo(1);
            assertThat(rows[1].vacancyId()).isEqualTo(v2);
            assertThat(rows[1].proposals()).isEqualTo(1);

            VacancyAnalyticsResponse[] company1 = client.get("/api/analytics/vacancies", "company", 1L)
                    .json(VacancyAnalyticsResponse[].class);
            assertThat(company1).hasSize(1);
            assertThat(company1[0].vacancyId()).isEqualTo(v1);

            VacancyAnalyticsResponse[] company2 = client.get("/api/analytics/vacancies", "company", 2L)
                    .json(VacancyAnalyticsResponse[].class);
            assertThat(company2).hasSize(1);
            assertThat(company2[0].vacancyId()).isEqualTo(v2);
        }
    }
}
```

Проверка:

```bash
mvn test
```

Ожидаемо: 13 тестов, 0 ошибок.

Примеры запросов:

```bash
curl http://localhost:8080/api/vacancies/1/applications.csv -H 'X-Role: recruiter'
curl http://localhost:8080/api/analytics/vacancies -H 'X-Role: recruiter'
curl http://localhost:8080/api/analytics/vacancies -H 'X-Role: company' -H 'X-Company-Id: 1'
```

Если вы делаете бонус, обновите README: уберите строку о том, что дополнительные задания не реализованы, и добавьте два новых endpoint в docs/api.md.

Важно: сначала закройте обязательные 13 операций, 12 сценариев и 11 тестов. Бонус делайте только после мержа шага 8 и только если осталось время.
