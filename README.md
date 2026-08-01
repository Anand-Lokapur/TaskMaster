# TaskMaster Backend (Spring Boot)

TaskMaster is a backend system for task tracking and team collaboration.

It supports:
- User registration/login with JWT auth
- Task CRUD, assignment, filtering, and search
- Team and project management
- Comments and file attachments on tasks
- Notifications
- AI helper endpoints for description/summary

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA + Hibernate
- Flyway (DB migrations)
- PostgreSQL
- Springdoc OpenAPI (Swagger UI)
- WebSocket (STOMP) for real-time notifications

## Project Structure

- `src/main/java/com/taskmaster/controller` - REST controllers
- `src/main/java/com/taskmaster/service` - business logic
- `src/main/java/com/taskmaster/repository` - data access
- `src/main/java/com/taskmaster/model` - entities
- `src/main/resources/application.properties` - runtime configuration
- `src/main/resources/db/migration` - Flyway migrations

## Prerequisites

- JDK 17+
- Maven 3.8+
- PostgreSQL 12+

## Database Setup (PostgreSQL)

1. Ensure PostgreSQL is running (default: localhost:5432)
2. Create database:
   - `CREATE DATABASE taskmaster;`
3. Update DB credentials in `src/main/resources/application.properties` (if not localhost/postgres):
   - `spring.datasource.url=jdbc:postgresql://localhost:5432/taskmaster`
   - `spring.datasource.username=postgres`
   - `spring.datasource.password=<your-password>`
4. On app startup, Flyway runs `V1__init.sql` and creates all tables.

## Run the Application

From project root:

- `mvn clean install`
- `mvn spring-boot:run`

App base URL:

- `http://localhost:8080`

## API Documentation

Once app is running:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Authentication

- Uses JWT Bearer tokens.
- Public endpoints:
  - `/auth/register`
  - `/auth/login`
  - `/auth/refresh`
  - `/auth/logout`
  - Swagger/OpenAPI endpoints
- For protected endpoints, send header:
  - `Authorization: Bearer <access_token>`

## Core API Endpoints

### Auth

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/refresh?refreshToken=...`
- `POST /auth/logout`

### Users

- `GET /users/{id}`
- `PUT /users/{id}`
- `POST /users/{id}/change-password?oldPassword=...&newPassword=...`
- `DELETE /users/{id}`
- `GET /users`
- `GET /users/search?q=...`

### Tasks

- `POST /tasks?createdById=...`
- `GET /tasks/{id}`
- `PUT /tasks/{id}`
- `DELETE /tasks/{id}`
- `PUT /tasks/{id}/status?status=TODO|IN_PROGRESS|REVIEW|COMPLETED`
- `PUT /tasks/{id}/assign?assigneeId=...`
- `GET /tasks/assigned/{userId}`
- `GET /tasks/project/{projectId}`
- `GET /tasks/team/{teamId}`
- `GET /tasks/search?q=...`
- `GET /tasks?status=...`
- `GET /tasks?priority=LOW|MEDIUM|HIGH|CRITICAL`

### Teams

- `POST /teams?teamLeadId=...`
- `GET /teams/{id}`
- `PUT /teams/{id}`
- `DELETE /teams/{id}`
- `GET /teams`
- `GET /teams/user/{userId}`
- `POST /teams/{teamId}/members?userId=...&role=TEAM_LEAD|MEMBER|VIEWER`
- `DELETE /teams/{teamId}/members/{userId}`
- `GET /teams/search?q=...`

### Projects

- `POST /projects?createdById=...`
- `GET /projects/{id}`
- `PUT /projects/{id}`
- `DELETE /projects/{id}`
- `GET /projects`
- `GET /projects/team/{teamId}`
- `GET /projects/search?q=...`

### Comments

- `GET /tasks/{taskId}/comments`
- `POST /tasks/{taskId}/comments?userId=...`
- `PUT /comments/{id}`
- `DELETE /comments/{id}`

### Attachments

- `GET /tasks/{taskId}/attachments`
- `POST /tasks/{taskId}/attachments?userId=...` (multipart/form-data, field: `file`)
- `GET /attachments/{id}`
- `DELETE /attachments/{id}`

### Notifications

- `GET /notifications/user/{userId}`
- `GET /notifications/user/{userId}/unread`
- `GET /notifications/user/{userId}/count`
- `PUT /notifications/{id}/read`
- `PUT /notifications/user/{userId}/read-all`
- `DELETE /notifications/{id}`

### AI Helpers (optional)

- `POST /ai/generate-description?input=...`
- `POST /ai/summarize?text=...`

## File Upload Notes

- Max file size: `100MB`
- Upload directory: `uploads/`
- Allowed extensions are validated in `AttachmentService`

## Real-time Notifications

- WebSocket endpoint: `/ws`
- STOMP broker enabled for `/topic` and `/queue`
- App destination prefix: `/app`

## Environment Variables (optional)

- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `OPENAI_API_KEY`

## Current Status

Implemented:
- Auth, users, tasks, teams, projects
- Comments and attachments
- Notifications
- Swagger/OpenAPI docs
- Flyway migration
- WebSocket config
- AI helper endpoints

Recommended next:
- Unit tests and integration tests
- Docker Compose for MySQL + app
- Production hardening (secrets, profiles, stricter auth flow)
