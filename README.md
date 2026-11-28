# MediCare360 – Hospital Management System

MediCare360 is a backend application for managing hospital operations, built using Java and Spring Boot. It provides REST APIs for patient management, doctor management, appointments, medical records, prescriptions, laboratory tests, and billing.

## Tech Stack

- Java 17
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA & Hibernate
- MySQL 8
- Maven
- Swagger / OpenAPI
- Docker & Docker Compose
- Git & GitHub

## Key Features

- User registration and login with JWT authentication
- Role-based access control (Admin, Doctor, Patient)
- Patient and doctor profile management
- Department management
- Appointment booking and status management
- Medical records management
- Prescription management
- Laboratory test management
- Billing and payment management
- Pagination and sorting for doctor listings
- Global exception handling
- API documentation using Swagger
- Docker-based application and database setup

## Architecture

The application follows a layered architecture:

Controller → Service → Repository → Database

- **Controller:** Handles incoming REST API requests.
- **Service:** Contains business logic.
- **Repository:** Handles database operations using Spring Data JPA.
- **Database:** Stores application data in MySQL.

## Running with Docker

### Prerequisites

- Docker Desktop
- Docker Compose

### 1. Configure environment variables

Open PowerShell in the project directory and set:

```powershell
$secure = Read-Host "Enter Docker MySQL password" -AsSecureString
$env:MYSQL_ROOT_PASSWORD = [System.Net.NetworkCredential]::new("", $secure).Password
$env:MEDICARE_JWT_SECRET = [Environment]::GetEnvironmentVariable("MEDICARE_JWT_SECRET", "User")
```

Make sure your JWT secret is configured in your environment.

### 2. Build and start containers

```powershell
docker compose up --build -d
```

### 3. Check container status

```powershell
docker compose ps
```

### 4. Access Swagger documentation

http://localhost:8081/swagger-ui/index.html

The application runs on port **8081**. Docker MySQL is exposed on port **3307**.

## Running Locally

1. Configure MySQL and create the `medicare360_db` database.
2. Configure the database connection in `application.properties`.
3. Set the `MEDICARE_JWT_SECRET` environment variable.
4. Run:

```powershell
.\mvnw.cmd spring-boot:run
```

## API Documentation

Swagger UI:

http://localhost:8081/swagger-ui/index.html

## Project Status

Core backend modules have been implemented and tested. Docker containerization and Swagger API testing have been completed.

## Future Enhancements

- Frontend integration
- Automated unit and integration testing
- CI/CD pipeline
- Cloud deployment
- Monitoring and centralized logging

## Screenshots

### Swagger API Overview

![Swagger API Overview](screenshots/swagger-overview.png)

## Author

Jyoti Achary

Java Backend Developer