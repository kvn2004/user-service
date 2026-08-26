# user-service

User domain microservice — handles registration, login, JWT issuance, and user profiles.

```
Student Name:   <YOUR_NAME>
Student Number: <YOUR_STUDENT_NUMBER>
Slack Handle:   <OPTIONAL>
GCP Project ID: <YOUR_GCP_PROJECT_ID>
```

## Overview

- Storage: PostgreSQL (local) / Cloud SQL PostgreSQL (GCP)
- Issues and validates JWT bearer tokens
- Roles: `STUDENT`, `ADMIN`, `TECHNICIAN`
- Exposes `/api/auth/register`, `/api/auth/login`, `/api/users/me`, `/api/users/technicians`, `/api/users/{id}/public-profile`

## Prerequisites

- Java 25
- Maven 3.9+ (or use `./mvnw`)
- PostgreSQL 16+ running locally **or** Cloud SQL in GCP
- Eureka server and Config server running

## Local development

```bash
# Start PostgreSQL and create the database
createdb hostel_users

./mvnw clean package -DskipTests
./mvnw spring-boot:run
```

Service available at `http://localhost:8081`.
Health check: `http://localhost:8081/actuator/health`

## Running tests

```bash
./mvnw test
```

## Environment variables

See `.env.example` for the full list. Key variables:

| Variable | Description |
|---|---|
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | HS256 secret — min 32 chars, must match gateway |
| `CLOUD_SQL_INSTANCE` | GCP profile only: `project:region:instance` |

## PM2 (GCP VMs)

```bash
pm2 start ecosystem.config.cjs
pm2 status
pm2 logs user-service
pm2 save
pm2 startup
```
