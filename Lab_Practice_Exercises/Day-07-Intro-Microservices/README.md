# Day 07 — Introduction to Microservices (Monolith Baseline)

## Exercise 1: Monolithic Application Modules
Single Spring Boot application (`port 8080`) containing 4 modules:
1. **Department Module** (`/departments`)
2. **Course Module** (`/courses`)
3. **Student Module** (`/students`)
4. **Marks Module** (`/marks`)

## Exercise 2: Dependencies Between Modules
- `StudentService` → depends on `DepartmentService` (validates `departmentId` before saving a student)
- `MarksService` → depends on `StudentService` and `CourseService` (validates `studentId` and `courseId` before recording marks)
- `DepartmentService` & `CourseService` → independent core modules

## Exercise 3: Monolithic Architecture Diagram
```mermaid
flowchart TB
    Client["Client / Postman"] --> App["Single Spring Boot Application (Port 8080)"]
    subgraph App["Monolithic Application"]
        SC["StudentController / StudentService"]
        CC["CourseController / CourseService"]
        MC["MarksController / MarksService"]
        DC["DepartmentController / DepartmentService"]
        SC --> DC
        MC --> SC
        MC --> CC
    end
    App --> DB[("Single Shared Store / DB")]
```

## Exercise 4: Monolithic vs. Microservices Architecture
| Aspect | Monolithic Architecture | Microservices Architecture |
| --- | --- | --- |
| **Deployment** | Single deployable unit (one JAR/WAR) | Independent services deployed separately |
| **Scaling** | Must scale the entire application | Scale individual services (e.g., `Marks Service`) |
| **Database** | Shared database across all modules | Database-per-service (loose coupling) |
| **Communication** | In-process method calls (`StudentService` → `DepartmentService`) | Network calls via REST / OpenFeign / Kafka |
| **Fault Isolation** | One module crash can bring down the entire app | Failures isolated via Circuit Breakers (Resilience4J) |
| **Team Velocity** | Simple initially, slows down as codebase grows | Teams own and release services independently |

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```
