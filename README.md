# Multi-Task Board Backend

Spring Boot REST API backend for the **Multi-Task Board** full-stack task management application.

**Main Project / Frontend Repository:** https://github.com/VicTian1/multi-task-board-frontend  
**Live Demo:** https://multi-task-board-frontend.vercel.app  
**API Documentation:** https://multi-task-board-backend.onrender.com/swagger-ui/index.html

> **Note:** The production backend is hosted on a free-tier service and may take up to about a minute to wake after a period of inactivity.

## Overview

This repository contains the backend service for Multi-Task Board. It provides authenticated, user-scoped task management through a layered Spring Boot REST API backed by MySQL.

The backend handles authentication and authorization, task persistence, workflow status changes, persistent drag-and-drop ordering, request validation, and centralized exception handling.

For the complete project overview, frontend architecture, screenshots, deployment architecture, and database design, see the [main project repository](https://github.com/VicTian1/multi-task-board-frontend).

## Backend Features

- **JWT authentication** — stateless authentication implemented with Spring Security and JSON Web Tokens.
- **Secure password storage** — user passwords are hashed with BCrypt before persistence.
- **User-scoped authorization** — task operations are restricted to the authenticated user's data.
- **Task CRUD** — create, retrieve, update, and delete user-owned tasks.
- **Workflow management** — move tasks across To Do, Doing, and Done stages.
- **Persistent ordering** — task positions are reindexed and persisted after drag-and-drop operations.
- **Request validation** — Jakarta Validation enforces API input constraints.
- **Centralized error handling** — application and validation errors are converted into consistent HTTP responses.
- **Interactive API documentation** — Swagger UI documents the REST API and supports JWT-authenticated requests.

## Architecture

```mermaid
flowchart TD

    HTTP[HTTP / REST Requests]
    SEC[Spring Security + JWT]
    CTRL[Controllers]
    SVC[Services]
    REPO[Repositories]
    ENT[Entities]
    DB[(MySQL)]

    HTTP --> SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> REPO
    REPO --> ENT
    ENT --> DB

    DTO[Request / Response DTOs<br/>+ Jakarta Validation]
    DTO -. API boundary .-> CTRL

    EX[Global Exception Handling<br/>Cross-cutting concern]
```

The backend follows a layered architecture that separates HTTP request handling, business logic, persistence, and database access. Spring Security and JWT authentication protect application endpoints before requests reach the controllers, while DTOs and Jakarta Validation define and validate API input boundaries.

Centralized exception handling converts validation, application, and unexpected errors into consistent HTTP responses.

## Tech Stack

| Category | Technologies |
| --- | --- |
| **Language** | Java 17 |
| **Framework** | Spring Boot |
| **Security** | Spring Security, JWT, BCrypt |
| **Persistence** | Spring Data JPA |
| **Database** | MySQL |
| **Validation** | Jakarta Validation |
| **API Documentation** | OpenAPI / Swagger UI |
| **Deployment** | Docker, Render |

## API Documentation

Interactive OpenAPI documentation is available through Swagger UI:

**Swagger UI:** https://multi-task-board-backend.onrender.com/swagger-ui/index.html

Authentication and registration endpoints are publicly accessible. Task and label endpoints require a valid JWT.

To test protected endpoints through Swagger UI:

1. Log in through the authentication endpoint to obtain a JWT.
2. Select **Authorize** in Swagger UI.
3. Enter the JWT.
4. Execute protected task or label requests.

## Local Setup

### Prerequisites

- Java 17+
- MySQL
- Git

### 1. Clone the repository

```bash
git clone https://github.com/VicTian1/multi-task-board-backend-portfolio.git
cd multi-task-board-backend-portfolio
```

### 2. Set up the database

Create the local MySQL database and run the SQL scripts in order:

```text
src/main/resources/sql-scripts/01-create-database.sql
src/main/resources/sql-scripts/02-create-security-tables.sql
src/main/resources/sql-scripts/03-create-label-table.sql
src/main/resources/sql-scripts/04-create-task-table.sql
```

### 3. Configure environment variables

Provide the required environment variables:

```text
DB_USERNAME=<your-mysql-username>
DB_PASSWORD=<your-mysql-password>
JWT_SECRET=<your-jwt-secret>
```

Optional configuration includes:

```text
DB_URL=jdbc:mysql://localhost:3306/task_tracker
JWT_EXPIRATION_MS=86400000
FRONTEND_URL=http://localhost:5173
PORT=8080
```

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The API will run locally on port `8080` by default.

## Deployment

The production backend is containerized with Docker and deployed on Render. Database credentials, JWT secrets, and CORS origins are supplied through environment variables rather than committed credentials.

The production service connects to a managed MySQL database hosted on Aiven.