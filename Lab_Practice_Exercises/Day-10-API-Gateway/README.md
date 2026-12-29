# Day 10 — Spring Cloud Gateway

## Exercises Covered
- **Exercise 1**: Created `api-gateway` Spring Boot application on port `8080`.
- **Exercise 2**: Configured routes in `application.yml` with `StripPrefix=1`:
  - `/api/students/**` → `lb://student-service` (`/students/**`)
  - `/api/courses/**` → `lb://course-service` (`/courses/**`)
  - `/api/marks/**` → `lb://marks-service` (`/marks/**`)
- **Exercise 3**: Send all requests through `http://localhost:8080/api/...` using `postman_collection.json`.
- **Exercise 4**: Enabled Eureka discovery locator (`discovery.locator.enabled=true`) for service discovery-based routing (`lb://<service-name>`).
- **Exercise 5**: Compare direct service access vs. Gateway access (table below).

## Direct Service Access vs. API Gateway Access
| Aspect | Direct Service Access | API Gateway Access |
| --- | --- | --- |
| **Entry Point** | Multiple ports (`8081`, `8082`, `8083`) | Single port (`8080`) |
| **Client Coupling** | Clients must know every service host/port | Clients only know the Gateway URL |
| **Load Balancing** | Not built-in on client | Automatic via Eureka + `lb://` URIs |
| **CORS / Security** | Duplicated in every microservice | Centralized at the Gateway |
| **Monitoring / Logging** | Scattered across services | Unified entry point for filters/logging |

## Startup Order
1. `cd eureka-server; .\mvnw.cmd spring-boot:run` (Port `8761`)
2. `cd student-service; .\mvnw.cmd spring-boot:run` (Port `8081`)
3. `cd course-service; .\mvnw.cmd spring-boot:run` (Port `8082`)
4. `cd marks-service; .\mvnw.cmd spring-boot:run` (Port `8083`)
5. `cd api-gateway; .\mvnw.cmd spring-boot:run` (Port `8080`)
