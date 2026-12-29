# Wipro TalentNext – Full-Stack Lab Practice Exercises (Days 1–33)

[![Java 21](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x%20%2F%204.x-brightgreen?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-Vite-61DAFB?style=for-the-badge&logo=react)](https://react.dev/)
[![Angular](https://img.shields.io/badge/Angular-Material-DD0031?style=for-the-badge&logo=angular)](https://angular.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?style=for-the-badge&logo=typescript)](https://www.typescriptlang.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Event--Driven-231F20?style=for-the-badge&logo=apachekafka)](https://kafka.apache.org/)

A structured, day-by-day implementation of the **Wipro TalentNext Full-Stack** hands-on lab curriculum. This repository progresses from foundational **Spring Boot REST APIs** and **Microservices** to **React JS**, **TypeScript**, and **Angular** frontend applications.

---

## Tech Stack

| Layer | Technologies |
|---|---|
| **Backend** | Java 21, Spring Boot, Spring Data JPA, Spring Security, Spring Cloud (Eureka, OpenFeign, API Gateway), Resilience4J, Apache Kafka, OpenAPI / Swagger, JUnit 5, Mockito |
| **Frontend** | React (Vite), TypeScript, Angular, Angular Material, HTML5, CSS3 |
| **Database & Infra** | MySQL 8.0, Node.js, Maven, Docker & Docker Compose, Postman |

---

## Curriculum & Repository Structure

### 1. Backend & Microservices (`Day-01` – `Day-13`)

| Day | Folder | Topic & Key Concepts |
|---|---|---|
| 01 | [`Day-01-Spring-REST/`](./Day-01-Spring-REST) | Student CRUD REST API & Postman collection |
| 02 | [`Day-02-Spring-Data-JPA/`](./Day-02-Spring-Data-JPA) | MySQL connectivity & Spring Data JPA repositories |
| 03 | [`Day-03-JPA-Advanced/`](./Day-03-JPA-Advanced) | Pagination, sorting, entity relationships, custom JPQL |
| 04 | [`Day-04-Exception-Handling/`](./Day-04-Exception-Handling) | Custom exceptions, `@ControllerAdvice`, `@Valid` validation |
| 05 | [`Day-05-Spring-Testing/`](./Day-05-Spring-Testing) | Unit & integration testing with JUnit 5, Mockito, MockMvc |
| 06 | [`Day-06-OpenAPI-Swagger/`](./Day-06-OpenAPI-Swagger) | API documentation with Springdoc OpenAPI & Swagger UI |
| 07 | [`Day-07-Intro-Microservices/`](./Day-07-Intro-Microservices) | 4-module monolith baseline architecture |
| 08 | [`Day-08-Convert-Microservices/`](./Day-08-Convert-Microservices) | Decomposing into Student (`8081`), Course (`8082`), and Marks (`8083`) services |
| 09 | [`Day-09-Eureka-Feign/`](./Day-09-Eureka-Feign) | Service discovery with Eureka (`8761`) & declarative REST clients via OpenFeign |
| 10 | [`Day-10-API-Gateway/`](./Day-10-API-Gateway) | Centralized routing with Spring Cloud API Gateway |
| 11 | [`Day-11-Resilience4J/`](./Day-11-Resilience4J) | Fault tolerance with Circuit Breaker (`CLOSED` / `OPEN` / `HALF_OPEN`) & fallbacks |
| 12 | [`Day-12-Apache-Kafka/`](./Day-12-Apache-Kafka) | Event-driven messaging with Kafka producer, consumer & `student-events` topic |
| 13 | [`Day-13-Backend-Mini-Project/`](./Day-13-Backend-Mini-Project) | Integrated backend microservices mini-project |

### 2. React JS (`Day-14` – `Day-23`)

| Day | Folder | Topic & Key Concepts |
|---|---|---|
| 14 | [`Day-14-React-Setup/`](./Day-14-React-Setup) | Vite + React project setup & `Welcome` component |
| 15 | [`Day-15-React-Components/`](./Day-15-React-Components) | Functional components: `Header`, `Footer`, `StudentList`, `StudentCard` |
| 16 | [`Day-16-React-Props-State/`](./Day-16-React-Props-State) | `useState` counter, marks calculator, and live search |
| 17 | [`Day-17-React-Events-Lifecycle/`](./Day-17-React-Events-Lifecycle) | Event handling, `useRef`, class lifecycle vs `useEffect` |
| 18 | [`Day-18-React-Forms/`](./Day-18-React-Forms) | Controlled & uncontrolled forms with client-side validation |
| 19 | [`Day-19-React-HOC-RenderProps/`](./Day-19-React-HOC-RenderProps) | Reusable logic with `withLogger` HOC & Render Props |
| 20 | [`Day-20-React-Context-Router/`](./Day-20-React-Context-Router) | Context API, authentication state & Protected Routes |
| 21 | [`Day-21-Routing-NodeJS/`](./Day-21-Routing-NodeJS) | Nested/dynamic routing & Node.js HTTP server |
| 22 | [`Day-22-React-Backend-Integration/`](./Day-22-React-Backend-Integration) | Full CRUD integration using Fetch API |
| 23 | [`Day-23-React-Mini-Project/`](./Day-23-React-Mini-Project) | React Student Management dashboard mini-project |

### 3. TypeScript & Angular (`Day-24` – `Day-33`)

| Day | Folder | Topic & Key Concepts |
|---|---|---|
| 24 | [`Day-24-TypeScript/`](./Day-24-TypeScript) | TypeScript fundamentals, OOP, interfaces, generics & arrays |
| 25 | [`Day-25-Angular-CLI/`](./Day-25-Angular-CLI) | Angular CLI workspace setup & core components |
| 26 | [`Day-26-Angular-Components-Data-Binding/`](./Day-26-Angular-Components-Data-Binding) | Interpolation, property, event & two-way binding (`[(ngModel)]`) |
| 27 | [`Day-27-Angular-Directives-Pipes/`](./Day-27-Angular-Directives-Pipes) | Control flow (`@if`, `@for`, `@switch`), `ngClass`, built-in pipes |
| 28 | [`Day-28-Angular-Nested-Components/`](./Day-28-Angular-Nested-Components) | Parent-child communication with `@Input` & `@Output` |
| 29 | [`Day-29-Angular-Lifecycle/`](./Day-29-Angular-Lifecycle) | Lifecycle hooks: `ngOnInit`, `ngAfterViewInit`, `ngOnDestroy` |
| 30 | [`Day-30-Angular-Services-DI/`](./Day-30-Angular-Services-DI) | `StudentService` & Angular Dependency Injection |
| 31 | [`Day-31-Angular-Routing-REST/`](./Day-31-Angular-Routing-REST) | Dynamic routing & REST integration via `HttpClient` |
| 32 | [`Day-32-Angular-Forms/`](./Day-32-Angular-Forms) | Template-driven & Reactive Forms with validation |
| 33 | [`Day-33-Angular-Material-Evaluation/`](./Day-33-Angular-Material-Evaluation) | Angular Material dashboard (`MatToolbar`, `MatTable`, filtering) |

---

## Prerequisites

- **Java Development Kit (JDK) 21**
- **Maven 3.9+** (or use the included `mvnw` / `mvnw.cmd` wrapper)
- **Node.js 18+** and **npm**
- **MySQL 8.0** (for JPA and Microservices labs)
- **Docker Desktop** (optional, for Kafka / MySQL containers)

---

## Quick Start

### Running a Spring Boot Lab
```powershell
cd Day-01-Spring-REST
.\mvnw.cmd spring-boot:run
```

### Running a React Lab
```powershell
cd Day-14-React-Setup\student-react-app
npm install
npm run dev
```

### Running an Angular Lab
```powershell
cd Day-25-Angular-CLI\student-angular-app
npm install
npx ng serve
```
