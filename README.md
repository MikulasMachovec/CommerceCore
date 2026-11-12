# CommerceCore

Backend-only e-commerce microservices project built with Java 21, Spring Boot, and MySQL.

## Architecture

| Service | Port | Responsibility |
|---|---|---|
| API Gateway | 8080 | API routing and security (planned) |
| User Service | 8081 | Authentication and user management |
| Product Service | 8082 | Product catalog and inventory |
| Order Service | 8083 | Orders and order history |

Each business service owns a separate MySQL database.

## Technologies

- Java 21
- Spring Boot
- Spring Cloud Gateway
- Spring Data JPA
- Spring Boot Actuator
- MySQL 8.4
- Flyway
- Maven Multi-Module
- Docker Compose

## Current Progress

**Milestone 1 — Infrastructure**

- [x] Maven multi-module architecture
- [x] Four Spring Boot applications
- [x] Docker Compose with MySQL
- [x] Separate databases and database accounts
- [x] Flyway database migrations
- [x] Actuator health endpoints

**Upcoming features**

- JWT authentication and authorization
- Product CRUD API
- Stock reservations
- Order processing
- Inter-service REST communication
- Automated testing
- OpenAPI / Swagger documentation

## Local Setup

### Requirements

- Java 21
- Docker Desktop with Docker Compose

Maven Wrapper is included; a global Maven installation is not required.

### Start MySQL

Copy `.env.example` to `.env` and replace the example credentials.

```powershell
docker compose up -d
```

The MySQL container is exposed on `localhost:3307`.

The three application databases and their users must currently be created manually as documented during setup.

### Build

```powershell
.\mvnw.cmd clean package -DskipTests
```

### Run Applications

Load database environment variables into the terminal process, then run each service in a separate terminal:

```powershell
.\mvnw.cmd -pl user-service spring-boot:run
.\mvnw.cmd -pl product-service spring-boot:run
.\mvnw.cmd -pl order-service spring-boot:run
.\mvnw.cmd -pl api-gateway spring-boot:run
```

### Health Endpoints

- http://localhost:8080/actuator/health
- http://localhost:8081/actuator/health
- http://localhost:8082/actuator/health
- http://localhost:8083/actuator/health

## Database Ownership

| Database | Owner |
|---|---|
| `users_db` | User Service |
| `products_db` | Product Service |
| `orders_db` | Order Service |

All database schema changes are managed by Flyway.

## Project Goal

Demonstrate microservice architecture, secure REST APIs, distributed transactions, inventory consistency, and backend testing.
