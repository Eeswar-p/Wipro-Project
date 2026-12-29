# Day 08 — Convert Monolith into Microservices

## Services & Ports
1. **Student Service** (`student-service/`) — Port `8081`, Database `student_service_db`
2. **Course Service** (`course-service/`) — Port `8082`, Database `course_service_db`
3. **Marks Service** (`marks-service/`) — Port `8083`, Database `marks_service_db`

## How to Run Each Service Independently
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
cd student-service; .\mvnw.cmd spring-boot:run
cd course-service; .\mvnw.cmd spring-boot:run
cd marks-service; .\mvnw.cmd spring-boot:run
```

## Testing with Postman
Import `postman_collection.json` into Postman to test:
- `http://localhost:8081/students`
- `http://localhost:8082/courses`
- `http://localhost:8083/marks`
