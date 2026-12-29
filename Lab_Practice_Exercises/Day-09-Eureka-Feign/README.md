# Day 09 — Netflix OSS and Spring Cloud (Eureka + OpenFeign + LoadBalancer)

## Services
1. **Eureka Discovery Server** (`eureka-server/`) — Port `8761` (`http://localhost:8761`)
2. **Student Service** (`student-service/`) — Port `8081` (registered as `student-service`)
3. **Course Service** (`course-service/`) — Port `8082` (registered as `course-service`)
4. **Marks Service** (`marks-service/`) — Port `8083` (registered as `marks-service`, uses `@FeignClient` + Spring Cloud LoadBalancer to call `student-service` and `course-service`)

## Startup Order
1. `cd eureka-server; .\mvnw.cmd spring-boot:run`
2. `cd student-service; .\mvnw.cmd spring-boot:run`
3. `cd course-service; .\mvnw.cmd spring-boot:run`
4. `cd marks-service; .\mvnw.cmd spring-boot:run`

## Verify
- Open Eureka Dashboard: `http://localhost:8761`
- Test OpenFeign aggregation endpoint: `GET http://localhost:8083/marks/student/1/details`
