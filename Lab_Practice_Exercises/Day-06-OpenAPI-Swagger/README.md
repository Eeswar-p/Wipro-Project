# Day 06 — API Documentation using OpenAPI

## Objectives
- **Exercise 1**: Integrate `springdoc-openapi-starter-webmvc-ui` (`3.3.0`) into the Student Management application.
- **Exercises 2 & 3**: Document all `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` APIs with `@Tag`, `@Operation`, `@Parameter`, `@ApiResponse`, and `@Schema`.
- **Exercise 4**: Open Swagger UI and execute the APIs.

## Swagger UI & OpenAPI URLs
Once the application is running:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
docker compose up -d
.\mvnw.cmd spring-boot:run
```
