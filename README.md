# Task API

A small REST API for managing tasks, built with **Spring Boot 4.2** and **Java 21**.

It shows a layered Spring design, request validation, consistent error responses, OpenAPI documentation, and tests at the unit, web, and database levels.

## Tech stack

| Area | Choice |
|---|---|
| Language / framework | Java 21, Spring Boot 4.2 (Spring MVC, Spring Data JPA) |
| Database | PostgreSQL 17 via Docker Compose; in-memory H2 for local runs and tests |
| Validation | Jakarta Bean Validation (`@NotBlank`, `@Size`) |
| Errors | RFC 9457 Problem Details (`application/problem+json`) |
| API docs | springdoc-openapi (Swagger UI + `openapi.yaml`) |
| Tests | JUnit 5, Mockito, MockMvc (`@WebMvcTest`), `@DataJpaTest` |

## Run it

**Quick start (in-memory H2, no setup):**

```bash
./mvnw spring-boot:run
```

**With PostgreSQL in Docker:**

```bash
./mvnw clean package
docker compose up --build
```

The API runs at `http://localhost:8080`. To use another port, add `-Dspring-boot.run.arguments=--server.port=8081`.

## API

Interactive docs: **http://localhost:8080/swagger-ui.html** · Spec: `/v3/api-docs` (copy committed as [`openapi.yaml`](openapi.yaml))

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/api/v1/tasks` | List tasks; optional `?completed=true\|false` | 200 |
| GET | `/api/v1/tasks/{id}` | Get one task | 200 |
| POST | `/api/v1/tasks` | Create a task | 201 + `Location` header |
| PUT | `/api/v1/tasks/{id}` | Update a task | 200 |
| DELETE | `/api/v1/tasks/{id}` | Delete a task | 204 |

**Request body** (POST and PUT):

```json
{ "title": "Prep for interview", "completed": false }
```

`title` is required (max 200 characters). `completed` is optional and defaults to `false`.

**Error responses** use Problem Details:

```json
{ "status": 400, "title": "Invalid request", "detail": "Request validation failed",
  "errors": { "title": "title is required" } }
```

A missing task returns `404` with `"detail": "Task 99 not found"`.

### Try it with curl

```bash
curl -i -X POST localhost:8080/api/v1/tasks -H 'Content-Type: application/json' -d '{"title":"Prep for interview"}'
curl -i localhost:8080/api/v1/tasks
curl -i localhost:8080/api/v1/tasks?completed=false
```

## Project structure

```
src/main/java/com/example/demo/
├── controller/   TaskController: HTTP endpoints (/api/v1/tasks)
├── service/      TaskService: business logic, throws TaskNotFoundException
├── repository/   TaskRepository: Spring Data JPA queries
├── model/        Task: JPA entity
├── dto/          TaskRequest / TaskResponse: API contract, separate from the entity
├── exception/    TaskNotFoundException, GlobalExceptionHandler (Problem Details)
└── config/       OpenApiConfig: API title and version for the docs
```

Request flow: **Controller → Service → Repository → Database**. The controller only handles HTTP concerns and DTO mapping, the service holds the rules, and the repository talks to the database.

## Tests

```bash
./mvnw test
```

| Test class | Level | What it covers |
|---|---|---|
| `TaskServiceTest` | Unit (Mockito, no Spring) | Create, filter, update, delete, not-found cases, default values |
| `TaskControllerTest` | Web (`@WebMvcTest` + MockMvc) | Status codes, JSON shape, `Location` header, 400 validation, 404 errors |
| `TaskRepositoryTest` | Database (`@DataJpaTest`, H2) | The `findByCompleted` query |
| `DemoApplicationTests` | Full context | The application starts |

## Design notes

- **DTOs instead of exposing the entity.** Clients can't set `id` or other internal fields, and the database model can change without breaking the API.
- **Versioned path (`/api/v1`).** Leaves room for breaking changes in a `/v2` without disrupting existing clients.
- **One error format.** `GlobalExceptionHandler` maps exceptions to Problem Details, so every error has the same shape.

## Possible next steps

- Flyway migrations instead of `ddl-auto=update`
- Pagination and sorting on the list endpoint
- Integration tests against real PostgreSQL with Testcontainers
- GitHub Actions CI to run the tests on every push
