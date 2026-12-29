# Day 11 — Circuit Breaker using Resilience4J

## Exercises Covered
- **Exercise 1**: Integrated Resilience4J (`spring-cloud-starter-circuitbreaker-resilience4j`) + OpenFeign + Actuator into `student-service`.
- **Exercise 2**: Configured `courseService` circuit breaker in `application.properties`:
  - `slidingWindowSize=4`, `minimumNumberOfCalls=4`
  - `failureRateThreshold=50` (%)
  - `waitDurationInOpenState=5s`
  - `permittedNumberOfCallsInHalfOpenState=2`
  - Fallback method: `courseServiceFallback()`
- **Exercises 3–4**: Stop `course-service` and call `GET http://localhost:8081/students/1/course/1` to verify the fallback response.
- **Exercise 5**: Observe `CLOSED` → `OPEN` → `HALF_OPEN` → `CLOSED` via:
  - `GET http://localhost:8081/students/circuit-breaker/state`
  - `GET http://localhost:8081/actuator/circuitbreakers`
  - `GET http://localhost:8081/actuator/circuitbreakerevents`

## How to Run Tests
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
cd student-service
.\mvnw.cmd test
```
