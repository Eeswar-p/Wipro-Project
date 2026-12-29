# Day 03 — Spring Data JPA Advanced Operations

## Objectives
- **Exercise 1 (Pagination & Sorting)**:
  - Display students page by page (`/students/page?page=0&size=2&sortBy=studentName&direction=asc`)
  - Sort students by name (`/students/sorted/name`)
  - Sort students by marks (`/students/sorted/marks`)
  - Retrieve students belonging to a particular department (`/students/department/{departmentName}`)
- **Exercise 2 (Entity Relationships)**:
  - `Student` ↔ `Address` (One-to-One)
  - `Department` ↔ `Student` (One-to-Many)
  - `Student` ↔ `Course` (Many-to-Many via `student_courses` join table)
- **Exercise 3 (Custom JPQL Queries)**:
  - `/students/jpql/department/{departmentName}`
  - `/students/jpql/top/{minMarks}`
  - `/students/jpql/course/{courseName}`

## How to Run
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
docker compose up -d
.\mvnw.cmd spring-boot:run
```
