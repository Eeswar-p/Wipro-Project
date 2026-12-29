# Day 05 — Spring Testing and Mocking

## Objectives
- **Exercises 1–3 (`StudentServiceTest`)**: JUnit 5 + Mockito unit tests using `@Mock`, `@InjectMocks`, `when()`, `thenReturn()`, and `verify()` for:
  1. Student creation
  2. Student retrieval
  3. Student not found (`StudentNotFoundException`)
  4. Student deletion
- **Exercise 4 (`StudentJpaApiApplicationTests`)**: REST endpoint integration tests using `MockMvc`.

## How to Run Tests
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\mvnw.cmd test
```
