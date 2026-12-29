# GenAI and Backend Evaluation (Exercises 1–4)

## Exercise 1: Sample REST API Test Cases
| ID | Endpoint | Input | Expected Status | Expected Result |
| --- | --- | --- | --- | --- |
| TC-01 | `POST /api/students` | Valid student JSON | `201 Created` | Student persisted & Kafka event published |
| TC-02 | `POST /api/students` | Blank `studentName`, bad `email`, `marks=150` | `400 Bad Request` | `fieldErrors` returned by `@ControllerAdvice` |
| TC-03 | `GET /api/students/999` | Non-existent ID | `404 Not Found` | `StudentNotFoundException` JSON body |
| TC-04 | `POST /api/students` | Duplicate email | `409 Conflict` | `DuplicateStudentException` JSON body |
| TC-05 | `GET /api/students/1/course/1` | `course-service` down | `200 OK` | Resilience4J fallback payload (`fallback: true`) |
| TC-06 | `GET /api/marks/student/1/details` | Valid student & course IDs | `200 OK` | Aggregated student + course + score response |
| TC-07 | `GET /api/marks/events` | After `POST /api/students` | `200 OK` | Contains `student-events` registration payload |

## Exercise 2: Spring Boot Exception Explanation & Debugging
**Exception Example**: `FeignException$ServiceUnavailable` / `RuntimeException: course-service down`
- **Root Cause**: `student-service` attempted to call `course-service` via OpenFeign (`lb://course-service`), but no healthy instance was registered in Eureka or the instance was unreachable.
- **Debugging Steps**:
  1. Check Eureka Dashboard (`http://localhost:8761`) to verify `COURSE-SERVICE` is `UP`.
  2. Verify `course-service` is running on port `8082` and has no startup errors.
  3. Inspect `/actuator/circuitbreakers` on port `8081` to confirm whether the circuit breaker is `OPEN`, `HALF_OPEN`, or `CLOSED`.
  4. Verify `courseServiceFallback()` returns a graceful degraded response while recovering.

## Exercise 3: SQL Queries & Verification
```sql
-- Top scoring students per department
SELECT department, student_name, marks
FROM student_service_db.students
WHERE marks >= 85
ORDER BY department, marks DESC;

-- Average marks per department
SELECT department, ROUND(AVG(marks), 2) AS avg_marks
FROM student_service_db.students
GROUP BY department;

-- Marks count per student
SELECT student_id, COUNT(*) AS courses_graded, AVG(score) AS avg_score
FROM marks_service_db.marks
GROUP BY student_id;
```
Verified against the schemas defined in `database/init-databases.sql`.

## Exercise 4: Code Review of `StudentService`
**Possible Improvements Identified**:
1. **DTO Separation**: Accept/return request/response DTOs instead of exposing JPA `@Entity` directly.
2. **Idempotency / Outbox Pattern**: Publishing to Kafka directly inside `createStudent()` can diverge if the DB commits and Kafka fails; use the transactional outbox pattern for production reliability.
3. **Explicit Exception Handling**: Throw `StudentNotFoundException` in `getStudentById()` / `deleteStudent()` rather than silently returning empty `Optional`.
4. **Pagination**: Return `Page<Student>` on `getAllStudents()` to avoid unbounded memory usage.
5. **Externalized Resilience Fallbacks**: Add metrics/logging counters inside `courseServiceFallback()` to alert operators when fallback traffic spikes.
