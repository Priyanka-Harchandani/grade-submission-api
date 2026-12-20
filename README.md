# Grade Submission API

A RESTful Grade Submission API built using **Java, Spring Boot, Spring Security, JWT, and JPA**. The application manages students, courses, course enrollments, and grade submissions through secured REST endpoints.

## Features

- **Student Management:** Retrieve student information.
- **Course Management:** Retrieve available courses.
- **Course Enrollment:** Enroll students in courses.
- **Grade Submission:** Submit grades for students enrolled in courses.
- **JWT Authentication:** Secure API endpoints using JSON Web Tokens.
- **User Registration:** Register users with credentials.
- **Input Validation:** Validate grade scores using custom validation.
- **Database Integration:** Persist application data using Spring Data JPA and H2.

## Tech Stack

- Java
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- JWT Authentication
- H2 Database
- Maven
- REST APIs
- Postman

## Getting Started

### Prerequisites

- Java installed
- Git
- Postman (for API testing)

### Clone the Repository

```bash
git clone https://github.com/Priyanka-Harchandani/grade-submission-api.git
cd grade-submission-api
```

### Configure JWT Secret

The application reads its JWT signing secret from an environment variable.

Create the local configuration file:

`src/main/resources/application-local.properties`

Add:

```properties
jwt.secret=${JWT_SECRET}
```

Set the environment variable before starting the application.

**PowerShell:**

```powershell
$env:JWT_SECRET="your-generated-secret"
```

Keep your actual secret private. Do not commit `application-local.properties` or expose the secret in source control.

### Run the Application

```powershell
.\mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

## API Endpoints

All protected endpoints require a JWT in the `Authorization` header.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/user/register` | Register a user |
| POST | `/authenticate` | Authenticate and obtain a JWT |
| GET | `/student/all` | Retrieve all students |
| GET | `/course/all` | Retrieve all courses |
| PUT | `/course/{courseId}/student/{studentId}` | Enroll a student in a course |
| POST | `/grade/student/{studentId}/course/{courseId}` | Submit a grade |

### Authentication

1. Register a user using `/user/register`.
2. Authenticate using `/authenticate`.
3. Copy the JWT returned in the `Authorization` response header.
4. Include it in subsequent protected requests:

```http
Authorization: Bearer <your-jwt-token>
```

### Example: Register a User

**POST** `/user/register`

```json
{
  "username": "your-username",
  "password": "your-password"
}
```

### Example: Submit a Grade

**POST** `/grade/student/1/course/1`

```json
{
  "score": "A"
}
```

Include a valid JWT in the request header.

## Testing

Run the automated tests:

```powershell
.\mvnw clean test
```

The API endpoints can also be tested manually using Postman.

## Database

The project uses an H2 in-memory database for development.

- Database URL: `jdbc:h2:mem:grade-submission`
- H2 Console: `http://localhost:8080/h2`

**Note:** In-memory database contents are reset when the application restarts.

## Author

**Priyanka Harchandani**

- [LinkedIn](https://www.linkedin.com/in/priyanka-h-8ab751237)
- [GitHub](https://github.com/Priyanka-Harchandani)
- [Portfolio](https://priyanka-harchandani.github.io)
