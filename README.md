# Task Manager

A task management REST API built with Spring Boot 3.

## Tech Stack

- Java 17
- Spring Boot 3.3.x
- Spring Web, Spring Data JPA, Spring Validation
- H2 (in-memory, development) / PostgreSQL (production)
- Lombok
- Maven

## Getting Started

### Run

```bash
mvn spring-boot:run
```

### Build

```bash
mvn clean install
```

### Test

```bash
mvn test
```

### Mutation Testing

```bash
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Report generated at `target/pit-reports/`.

The application starts on `http://localhost:8080`.

## API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/tasks` | List all tasks |
| GET | `/api/tasks/{id}` | Get a task by ID |
| POST | `/api/tasks` | Create a new task |
| PUT | `/api/tasks/{id}/status` | Update task status |
| DELETE | `/api/tasks/{id}` | Delete a task |

## Task Model

| Field | Type | Notes |
|-------|------|-------|
| `id` | Long | Auto-generated |
| `title` | String | Required |
| `description` | String | Optional |
| `status` | Enum | `PENDING`, `IN_PROGRESS`, `DONE` |
| `createdAt` | LocalDateTime | Auto-generated |

> **Note:** A task with status `DONE` cannot be updated. Attempting to do so returns `422 Unprocessable Entity`. Create a new task instead.

## Usage Examples

**Create a task**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "My first task", "description": "Optional description"}'
```

**List all tasks**
```bash
curl http://localhost:8080/api/tasks
```

**Update task status**
```bash
curl -X PUT http://localhost:8080/api/tasks/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "IN_PROGRESS"}'
```

**Delete a task**
```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

## H2 Console

Available at `http://localhost:8080/h2-console` when running in development mode.

- **JDBC URL:** `jdbc:h2:mem:taskdb`
- **Username:** `sa`
- **Password:** *(empty)*

## Project Structure

```
src/main/java/com/example/taskmanager/
├── Application.java
├── controller/       # REST controllers
├── service/          # Business logic
├── repository/       # Spring Data JPA repositories
├── model/            # JPA entities
├── dto/              # Request/Response DTOs
└── exception/        # Exception handling
```
