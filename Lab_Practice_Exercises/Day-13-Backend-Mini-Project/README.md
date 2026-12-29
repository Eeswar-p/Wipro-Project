# Day 13 — Backend Mini Project & GenAI Evaluation

## Architecture Diagram
```mermaid
flowchart LR
    Client["Client / Postman / Frontend"] --> GW["API Gateway (8080)"]
    GW --> SS["Student Service (8081)"]
    GW --> CS["Course Service (8082)"]
    GW --> MS["Marks Service (8083)"]

    SS -.->|Register| EU["Eureka Server (8761)"]
    CS -.->|Register| EU
    MS -.->|Register| EU
    GW -.->|Discover| EU

    SS -->|"OpenFeign + Resilience4J"| CS
    MS -->|OpenFeign| SS
    MS -->|OpenFeign| CS

    SS -->|"Publish student-events"| K["Apache Kafka (9092)"]
    K -->|"Consume student-events"| MS

    SS --> DB1[("student_service_db")]
    CS --> DB2[("course_service_db")]
    MS --> DB3[("marks_service_db")]
```

## Included Features
- **Student Registration Service** (`student-service/`, Port `8081`) — MySQL, Kafka Producer, OpenFeign + Resilience4J, Swagger UI
- **Course Management Service** (`course-service/`, Port `8082`) — MySQL, Eureka Client, Swagger UI
- **Marks Management Service** (`marks-service/`, Port `8083`) — MySQL, OpenFeign Aggregation, Kafka Consumer, Swagger UI
- **Eureka Server** (`eureka-server/`, Port `8761`)
- **API Gateway** (`api-gateway/`, Port `8080`)
- **Infrastructure**: `docker-compose.yml` (MySQL 8.4 + Apache Kafka 3.9.0 KRaft) & `database/init-databases.sql`
- **GenAI Evaluation**: [genai-evaluation.md](./genai-evaluation.md)
- **Postman Collection**: [postman_collection.json](./postman_collection.json)

## Swagger UI URLs (when running)
- Student Service: `http://localhost:8081/swagger-ui.html`
- Course Service: `http://localhost:8082/swagger-ui.html`
- Marks Service: `http://localhost:8083/swagger-ui.html`

## Startup Order
1. `docker compose up -d` (starts MySQL + Kafka)
2. `cd eureka-server; .\mvnw.cmd spring-boot:run`
3. `cd student-service; .\mvnw.cmd spring-boot:run`
4. `cd course-service; .\mvnw.cmd spring-boot:run`
5. `cd marks-service; .\mvnw.cmd spring-boot:run`
6. `cd api-gateway; .\mvnw.cmd spring-boot:run`
