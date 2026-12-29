# Day 02 — Spring Data JPA and Database Connectivity

## Objectives
- **Exercise 1**: Connect Spring Boot with MySQL (`studentdb`), configure `application.properties`, create `Student` Entity and `StudentRepository` extending `JpaRepository`, and implement `save()`, `findAll()`, `findById()`, `deleteById()`.
- **Exercise 2**: Add custom repository methods: `findByDepartment()`, `findByStudentName()`, `findByMarksGreaterThan()`.
- **Exercise 3**: Verify the records in MySQL.

## Endpoints
| Method | Endpoint | Repository Method |
| --- | --- | --- |
| `GET` | `/students` | `findAll()` |
| `GET` | `/students/{id}` | `findById()` |
| `POST` | `/students` | `save()` |
| `PUT` | `/students/{id}` | `findById()` + `save()` |
| `DELETE` | `/students/{id}` | `deleteById()` |
| `GET` | `/students/department/{department}` | `findByDepartment()` |
| `GET` | `/students/name/{studentName}` | `findByStudentName()` |
| `GET` | `/students/marks/greater-than/{marks}` | `findByMarksGreaterThan()` |

## Running with MySQL
1. Start MySQL (either local MySQL on port `3306` with `root`/`root` or Docker):
   ```powershell
   docker compose up -d
   ```
2. Run the application:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
   .\mvnw.cmd spring-boot:run
   ```
3. Import `postman_collection.json` into Postman, execute requests, and verify records in MySQL using `db-verify.sql`.
