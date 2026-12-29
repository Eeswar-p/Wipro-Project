# Wipro TalentNext – Full-Stack Engineering Portfolio

[![Java 21](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.3-6DB33F?style=for-the-badge&logo=spring)](https://spring.io/projects/spring-cloud)
[![React 18](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react)](https://react.dev/)
[![Angular](https://img.shields.io/badge/Angular-Material-DD0031?style=for-the-badge&logo=angular)](https://angular.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?style=for-the-badge&logo=typescript)](https://www.typescriptlang.org/)
[![MySQL 8.0](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-KRaft-231F20?style=for-the-badge&logo=apachekafka)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)](https://www.docker.com/)

This repository contains my complete **Wipro TalentNext Full-Stack** work, organized into two main projects:

1. **[`Lab_Practice_Exercises/`](./Lab_Practice_Exercises)** — 33 days of structured hands-on labs covering **Spring Boot**, **Microservices**, **React JS**, **TypeScript**, and **Angular**.
2. **[`student-management-system/`](./student-management-system)** — A production-grade, **microservices-based Student Management System (SMS)** capstone built with **Java 21**, **Spring Boot 3.3.5**, **Spring Cloud Gateway**, **Netflix Eureka**, **Apache Kafka (KRaft)**, **MySQL 8.0**, and **React 18 + TypeScript + Tailwind CSS**.

---

## Repository Structure

```text
.
├── Lab_Practice_Exercises/        # Days 01–33 hands-on full-stack labs
│   ├── Day-01-Spring-REST/        # ... through Day-13 (Spring Boot & Microservices)
│   ├── Day-14-React-Setup/        # ... through Day-23 (React JS)
│   ├── Day-24-TypeScript/         # ... through Day-33 (TypeScript & Angular)
│   └── README.md
│
├── student-management-system/     # Full-stack microservices capstone project
│   ├── backend/                   # 10 Spring Boot / Cloud modules + common-lib
│   ├── frontend/sms-web/          # React 18 + TypeScript + Tailwind CSS portal
│   ├── infra/                     # MySQL init scripts, Kafka topics, RS256 keys
│   ├── scripts/                   # Startup, shutdown, and demo seed scripts
│   ├── docker-compose.yml
│   └── README.md
│
└── README.md
```

---

## Projects Overview

### 1. Lab Practice Exercises (`Lab_Practice_Exercises/`)
A day-by-day progression through modern full-stack development:
- **Days 01–13 (Backend & Microservices):** Spring REST, Spring Data JPA, JPQL, Exception Handling, JUnit 5/Mockito, OpenAPI/Swagger, Eureka, OpenFeign, API Gateway, Resilience4J, and Apache Kafka.
- **Days 14–23 (React JS):** Vite setup, components, props/state, hooks, forms, HOCs & render props, Context API, React Router, and backend CRUD integration.
- **Days 24–33 (TypeScript & Angular):** TypeScript OOP, Angular CLI, data binding, directives/pipes, `@Input`/`@Output`, lifecycle hooks, services/DI, `HttpClient`, reactive forms, and Angular Material.

> See [`Lab_Practice_Exercises/README.md`](./Lab_Practice_Exercises/README.md) for the full day-wise index and run instructions.

### 2. Student Management System (`student-management-system/`)
An end-to-end, event-driven microservices platform featuring:
- **Asymmetric JWT Auth (RS256 + JWKS)** with `HttpOnly` refresh cookies and RBAC (**Admin**, **Faculty**, **Student**).
- **8 Domain Microservices** (`auth`, `user`, `student`, `faculty`, `course`, `attendance`, `result`, `notification`) with **Database-per-Service** isolation on MySQL 8.0.
- **Service Discovery & Routing** via Netflix Eureka (`8761`) and Spring Cloud API Gateway (`8080`).
- **Event-Driven Notifications** powered by Apache Kafka (KRaft) with Dead-Letter Topic (`.dlt`) support.
- **Modern Web Portal** built with React 18, TypeScript, and Tailwind CSS.

> See [`student-management-system/README.md`](./student-management-system/README.md) for architecture diagrams, port/schema maps, and setup steps.
