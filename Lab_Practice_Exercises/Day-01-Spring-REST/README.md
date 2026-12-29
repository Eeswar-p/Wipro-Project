# Day 01 — Spring REST API Fundamentals

## Objective
Create a Spring Boot Student Management REST API application and test all CRUD endpoints.

## Project Structure
```text
Day-01-Spring-REST/
├── src/
│   ├── main/java/com/wipro/talentnext/student/
│   │   ├── StudentRestApiApplication.java
│   │   ├── model/Student.java
│   │   └── controller/StudentController.java
│   └── test/java/com/wipro/talentnext/student/
│       └── StudentRestApiApplicationTests.java
├── screenshots/
├── postman_collection.json
├── pom.xml
└── README.md
```

## Implemented Endpoints
| Method | Endpoint | Description | Status Code |
| --- | --- | --- | --- |
| `GET` | `/students` | Get all students | `200 OK` |
| `GET` | `/students/{id}` | Get student by ID | `200 OK` / `404 Not Found` |
| `POST` | `/students` | Create a new student | `201 Created` |
| `PUT` | `/students/{id}` | Update an existing student | `200 OK` / `404 Not Found` |
| `DELETE` | `/students/{id}` | Delete a student | `204 No Content` / `404 Not Found` |

## How to Run
```powershell
cd "p:\Wipro TalentNext\WTN-FullStack-Practice\Day-01-Spring-REST"
.\mvnw.cmd spring-boot:run
```

## Testing with Postman
Import `postman_collection.json` into Postman and run the 5 requests against `http://localhost:8080`.
Place your Postman output screenshots in the `screenshots/` folder before committing.
