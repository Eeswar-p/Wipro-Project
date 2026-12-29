# Student Management System (SMS)

[![Java 21](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot 3.3.5](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring)](https://spring.io/projects/spring-cloud)
[![React 18](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.7-3178C6?style=for-the-badge&logo=typescript)](https://www.typescriptlang.org/)
[![MySQL 8.0](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-3.8.0-231F20?style=for-the-badge&logo=apachekafka)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)

A production-grade, **microservices-based Student Management System** built with **Java 21**, **Spring Boot 3.3.5**, **Spring Cloud Gateway (WebFlux)**, **Netflix Eureka**, **MySQL 8.0**, **Apache Kafka (KRaft)**, and a modern **React 18 + TypeScript + Tailwind CSS** web portal.

---

## Screenshots

### Sign-In Portal
![SMS Login Portal](docs/images/login.jpg)

### Admin Dashboard
![SMS Admin Dashboard](docs/images/admin-dashboard.jpg)

---

## Architecture Overview

```mermaid
flowchart LR
  Client["React 18 + TypeScript Portal (:5173)"] --> GW["API Gateway (:8080, WebFlux)"]
  GW --> Eureka["Eureka Discovery (:8761)"]
  GW --> Auth["Auth Service (:8081)"]
  GW --> User["User Service (:8082)"]
  GW --> Student["Student Service (:8083)"]
  GW --> Faculty["Faculty Service (:8084)"]
  GW --> Course["Course Service (:8085)"]
  GW --> Attendance["Attendance Service (:8086)"]
  GW --> Result["Result Service (:8087)"]
  GW --> Notification["Notification Service (:8088)"]
  Auth & User & Student & Faculty & Course & Attendance & Result & Notification --> MySQL[("MySQL 8.0 (8 Schemas)")]
  Auth & Course & Attendance & Result --> Kafka(("Apache Kafka KRaft (:9092)"))
  Kafka --> Notification
```

---

## Key Engineering Highlights

- **Asymmetric JWT Authentication (RS256 + JWKS):** `auth-service` signs access tokens with an RSA-2048 private key and exposes a JWKS endpoint; `api-gateway` and downstream microservices validate tokens statelessly, with `HttpOnly` `SameSite=Lax` refresh cookies and token rotation.
- **Event-Driven Notifications (Kafka + DLT):** `user.registered`, `course.enrolled`, `attendance.low`, and `result.published` events are published to Apache Kafka (KRaft) and consumed asynchronously by `notification-service` with Dead-Letter Topic (`.dlt`) support.
- **Database-per-Service Isolation:** Each microservice owns its dedicated MySQL 8.0 schema (`sms_auth_db`, `sms_user_db`, `sms_student_db`, `sms_faculty_db`, `sms_course_db`, `sms_attendance_db`, `sms_result_db`, `sms_notification_db`).
- **Role-Based Access Control (RBAC):** Dedicated portals and APIs for **Admin**, **Faculty**, and **Student** roles.
- **Aggregated OpenAPI / Swagger UI:** Centralized API documentation at `http://localhost:8080/swagger-ui.html`.

---

## Service Port & Schema Map

| Module | Port | MySQL Schema | Base Package |
|---|---|---|---|
| `backend/common-lib` | — | — | `com.sms.common` |
| `backend/eureka-server` | `8761` | — | `com.sms.eureka` |
| `backend/api-gateway` | `8080` | — | `com.sms.gateway` |
| `backend/auth-service` | `8081` | `sms_auth_db` | `com.sms.auth` |
| `backend/user-service` | `8082` | `sms_user_db` | `com.sms.user` |
| `backend/student-service` | `8083` | `sms_student_db` | `com.sms.student` |
| `backend/faculty-service` | `8084` | `sms_faculty_db` | `com.sms.faculty` |
| `backend/course-service` | `8085` | `sms_course_db` | `com.sms.course` |
| `backend/attendance-service` | `8086` | `sms_attendance_db` | `com.sms.attendance` |
| `backend/result-service` | `8087` | `sms_result_db` | `com.sms.result` |
| `backend/notification-service` | `8088` | `sms_notification_db` | `com.sms.notification` |

---

## Quick Start

### 1. Prerequisites
- **JDK 21**, **Maven 3.9+**, **Docker Desktop**, **Node.js 18+**
- Local `.env` and RS256 keypair in `infra/keys/`:
  ```bash
  cp .env.example .env
  openssl genpkey -algorithm RSA -out infra/keys/private.pem -pkeyopt rsa_keygen_bits:2048
  openssl rsa -pubout -in infra/keys/private.pem -out infra/keys/public.pem
  ```

### 2. Start Backend & Infrastructure
```bash
./scripts/start-all.sh          # Add --build to force JAR rebuild, --with-frontend to also launch Vite
```

### 3. Seed Demo Data
```bash
./scripts/seed-demo-data.sh
```

### 4. Start Frontend
```bash
cd frontend/sms-web
cp .env.example .env
npm install
npm run dev
```

### 5. Stop Services
```bash
./scripts/stop-all.sh               # Stops Java/Vite processes
./scripts/stop-all.sh --down-infra  # Also stops MySQL & Kafka containers (preserves volumes)
```

---

## Service URLs & Demo Accounts

| Component | URL |
|---|---|
| **React Web Portal** | `http://localhost:5173` |
| **API Gateway** | `http://localhost:8080` |
| **Aggregated Swagger UI** | `http://localhost:8080/swagger-ui.html` |
| **Eureka Dashboard** | `http://localhost:8761` |

| Role | Email | Password |
|---|---|---|
| `ROLE_ADMIN` | `admin@sms.local` | `ChangeMe@123!` |
| `ROLE_FACULTY` | `demo.faculty01@sms.local` *(01–09)* | `Password@123` |
| `ROLE_STUDENT` | `demo.student01@sms.local` *(01–10)* | `Password@123` |

---

## Project Structure

```text
student-management-system/
├── backend/
│   ├── common-lib/            # Shared DTOs, exceptions, JWT/security helpers
│   ├── eureka-server/         # Service discovery
│   ├── api-gateway/           # Spring Cloud Gateway (WebFlux)
│   ├── auth-service/          # RS256 JWT, refresh tokens, JWKS
│   ├── user-service/          # User profiles & role management
│   ├── student-service/       # Student records
│   ├── faculty-service/       # Faculty records
│   ├── course-service/        # Departments, courses, offerings, enrollments
│   ├── attendance-service/    # Attendance tracking & low-attendance events
│   ├── result-service/        # Marks, SGPA/CGPA calculation, publishing
│   └── notification-service/  # Kafka consumer & in-app notifications
├── frontend/sms-web/          # React 18 + TypeScript + Vite + Tailwind CSS
├── infra/                     # MySQL init scripts & RSA keys
├── scripts/                   # Startup, shutdown, and demo-seeding scripts
└── docker-compose.yml         # MySQL 8.0 + Apache Kafka (KRaft)
```
