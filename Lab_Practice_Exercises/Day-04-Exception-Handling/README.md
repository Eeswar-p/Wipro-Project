# Day 04 — Exception Handling and REST API Validation

## Objectives
- **Exercise 1 (Custom Exceptions)**:
  - `StudentNotFoundException` (`404 Not Found`)
  - `DuplicateStudentException` (`409 Conflict`)
  - `InvalidMarksException` (`400 Bad Request`)
- **Exercise 2 (Global Exception Handling)**:
  - `GlobalExceptionHandler` using `@ControllerAdvice` and `@ExceptionHandler` returning structured `ErrorResponse` JSON
- **Exercise 3 (REST API Validation)**:
  - `@NotBlank` on `studentName` and `department`
  - `@Email` on `email`
  - `@Min(0)` / `@Max(100)` on `marks`
  - `@Valid` on `@RequestBody Student`

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
docker compose up -d
.\mvnw.cmd spring-boot:run
```
