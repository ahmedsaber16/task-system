# Task Management System (Microservices)

A microservices-based backend system for managing users and tasks, built with **Java**, **Spring Boot**, **Spring Security (JWT)**, **MySQL**, and **Docker Compose**.

## Architecture & Resilience Highlights

- **Service Decomposition:** Split into `user-service` and `task-service` following a **Database-per-Service** pattern (`userdb` and `taskdb`).
- **Synchronous Communication:** `task-service` communicates with `user-service` using `RestClient` with JWT header propagation and connection timeout handling.
- **Fault Tolerance by Operation:**
  - **Task Assignment (`PUT /api/tasks/assign/{taskId}/{userId}`):** Strictly validates user existence; returns `503 Service Unavailable` if `user-service` is down or `404 Not Found` if the user does not exist.
  - **Task Retrieval (`GET`):** Degrades gracefully if user lookup fails—returns `"unavailable"` when `user-service` is unreachable, `"unknown user"` when the assigned user is not found, or `"unassigned"` when no user is assigned.
- **Centralized Error Handling:** Unified `@RestControllerAdvice` (`GlobalExceptionHandler`) returning consistent `ApiResponse` payloads.

## Tech Stack

- **Backend:** Java, Spring Boot, Spring Security (JWT), Spring Data JPA, Bean Validation
- **Databases:** MySQL 8.4 (separate databases per service)
- **Containerization:** Docker & Docker Compose
- **Testing:** JUnit, Mockito

## Project Structure

```text
.
├── user-service/
│   ├── Dockerfile
│   └── ...
├── task-service/
│   ├── Dockerfile
│   └── ...
├── docker-compose.yml
├── .env.example
└── README.md
```

## How to Run

```bash
git clone [https://github.com/ahmedsaber16/task-system.git](https://github.com/ahmedsaber16/task-system.git)
cd task-system
cp .env.example .env
docker compose up -d --build
```

Services run on:
- `user-service`: `http://localhost:8085`
- `task-service`: `http://localhost:8086`

## Main Endpoints

| Service | Method | Endpoint | Description |
|---------|--------|----------|-------------|
| User | POST | `/users/create` | Register a new user |
| User | POST | `/users/login` | Login, returns a token |
| User | GET | `/api/users/userId/{id}` | Get user by ID |
| Task | GET | `/api/tasks/allTasks` | Get all tasks |
| Task | POST | `/api/tasks/create` | Create a task |
| Task | PUT | `/api/tasks/update/{id}` | Update a task |
| Task | DELETE | `/api/tasks/delete/{id}` | Delete a task |
| Task | PUT | `/api/tasks/assign/{taskId}/{userId}` | Assign task to user |

All endpoints except register/login require a JWT token:

```http
Authorization: Bearer <token>
```
