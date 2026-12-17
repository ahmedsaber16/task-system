# Task System (Microservices)

A small microservices system built with Spring Boot. User management and task management are two independent services, each with its own MySQL database, and everything runs together with Docker Compose.

## Architecture

```mermaid
graph LR
    Client[Client / Postman] --> US[user-service :8085]
    Client --> TS[task-service :8086]
    TS -->|REST| US
    US --> UDB[(user-db)]
    TS --> TDB[(task-db)]
```

## Services

| Service | Port | Responsibility | Database |
|---------|------|----------------|----------|
| user-service | 8085 | Registration, login, issues JWT tokens | user-db (MySQL) |
| task-service | 8086 | Task CRUD, assigning tasks to users | task-db (MySQL) |

## Design decisions

- **Database per service.** The task service stores only `assignedUserId`, not a foreign key to a user table, because users live in another database.
- **JWT across services.** The user service issues the token. Both services share the same secret, so the task service validates tokens locally without calling the user service.
- **Service-to-service calls.** The task service calls the user service with `RestClient`, forwarding the caller's token, with a 2s connect timeout and a 3s read timeout.
- **Failure handling.**
  - Reading a task still works when the user service is down (`assignedUserName` becomes `unavailable`).
  - Assigning a task returns `503` when the user service is down, because the user cannot be verified.
  - Assigning to a user that does not exist returns `404`.

## Run it

1. Copy `.env.example` to `.env` and set your own values.
2. Start everything:

```bash
docker compose up -d --build
```

3. user-service is on `http://localhost:8085`, task-service on `http://localhost:8086`.

To stop: `docker compose down` (add `-v` to also delete the databases).

## Main endpoints

**user-service**

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /users/create | Register a user |
| POST | /users/login | Login, returns a JWT |

**task-service** (all require `Authorization: Bearer <token>`)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/tasks/create | Create a task |
| GET | /api/tasks/allTasks | List all tasks |
| GET | /api/tasks/{id} | Get a task |
| PUT | /api/tasks/update/{id} | Update a task |
| DELETE | /api/tasks/delete/{id} | Delete a task |
| GET | /api/tasks/status/{status} | Filter by status |
| PUT | /api/tasks/assign/{taskId}/{userId} | Assign a task to a user |
| GET | /api/tasks/user/{id} | Tasks assigned to a user |

## Tech stack

Java, Spring Boot, Spring Security (JWT), Spring Data JPA, MySQL, Docker, Docker Compose.
