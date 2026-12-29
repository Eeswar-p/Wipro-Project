# Day 12 — Event-Driven Microservices using Apache Kafka

## Exercises Covered
- **Exercise 1**: Apache Kafka broker setup using KRaft mode (`docker-compose.yml`, port `9092`).
- **Exercise 2**: Topic `student-events` created via `kafka-init` container and Spring `NewTopic` bean (`KafkaTopicConfig`).
- **Exercises 3–4**: `StudentEventProducer` in `student-service` publishes a `StudentRegisteredEvent` JSON message whenever `POST /students` is called.
- **Exercises 5–6**: `StudentEventConsumer` in `marks-service` listens on `student-events` (`@KafkaListener`), logs/displays the received event, and stores recent events (exposed at `GET /marks/events`).
- **Exercise 7**: End-to-end workflow: `Student Registration → Kafka Producer → student-events topic → Kafka Consumer → Marks Service`.

## How to Run with Kafka
1. Start Kafka & create topic `student-events`:
   ```powershell
   docker compose up -d
   ```
2. Start services:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
   cd student-service; .\mvnw.cmd spring-boot:run
   cd marks-service; .\mvnw.cmd spring-boot:run
   ```
3. Register a student (`POST http://localhost:8081/students`) and verify the event received by Marks Service (`GET http://localhost:8083/marks/events`).

## Run Automated Tests (No Docker Required)
```powershell
cd student-service; .\mvnw.cmd test
cd marks-service; .\mvnw.cmd test
```
