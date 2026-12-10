# User Registration API

Spring Boot 3.5.7 (Java 21, Maven) REST API for user registration and CRUD, persisted in **MongoDB** through Spring Data MongoDB. Passwords are hashed with BCrypt, requests are validated with Jakarta Bean Validation, errors are handled globally, and the API is documented with Swagger UI.

## Prerequisites
- JDK 21
- Maven 3.9+
- A running MongoDB (local on `localhost:27017`, or a MongoDB Atlas cluster)

## Configuration
`src/main/resources/application.properties`
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/user_registration_db
```
For Atlas, use your `mongodb+srv://...` connection string (URL-encode special characters in the password and keep credentials out of source control, e.g. pass `--spring.data.mongodb.uri=...` or set the `SPRING_DATA_MONGODB_URI` environment variable). The database and the `users` collection are created on the first write.

## Quick start
```bash
mvn clean install
mvn spring-boot:run
```
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

`mvn test` runs the unit tests; they mock the repository, so MongoDB is not needed for them.

## Endpoints
| Method | Path | Result |
|---|---|---|
| POST | `/api/users/register` | 201 Created / 400 / 409 |
| GET | `/api/users` | 200 OK |
| GET | `/api/users/{id}` | 200 OK / 404 |
| PUT | `/api/users/{id}` | 200 OK / 400 / 404 / 409 |
| DELETE | `/api/users/{id}` | 204 No Content / 404 |

`{id}` is the MongoDB document id (a 24-character hex string such as `675a1f2b9c8e7d6a5b4c3d2e`).

A user has a `status` of `ACTIVE` or `INACTIVE`. New users are `ACTIVE`; send `"status"` in the `PUT` body to change it (if omitted, the current status is kept).

### Sample requests
Register:
```json
{
  "firstName": "Arun",
  "lastName": "Kumar",
  "email": "arun@example.com",
  "password": "StrongPass123",
  "mobileNumber": "9876543210"
}
```
Update:
```json
{
  "firstName": "Arun Raj",
  "lastName": "Kumar",
  "email": "arun@example.com",
  "mobileNumber": "9876543210",
  "status": "INACTIVE"
}
```

## Project structure
```
user-registration/
├── pom.xml
├── README.md
├── .gitignore
├── docs/
│   ├── build-guide.html                (MongoDB build guide)
│   └── legacy/                         (original ArrayList-edition guides)
└── src/
    ├── main/
    │   ├── java/com/training/userregistration/
    │   │   ├── UserRegistrationApplication.java
    │   │   ├── model/        User, Status
    │   │   ├── repository/   UserRepository
    │   │   ├── dto/          RegisterRequest, UpdateUserRequest, UserResponse
    │   │   ├── service/      UserService
    │   │   ├── controller/   UserController
    │   │   ├── config/       PasswordConfig, OpenApiConfig
    │   │   ├── common/       ApiResponse, ApiErrorResponse
    │   │   └── exception/    ResourceNotFoundException, DuplicateEmailException, GlobalExceptionHandler
    │   └── resources/
    │       └── application.properties
    └── test/java/com/training/userregistration/service/
        └── UserServiceTest.java
```

## Request flow
`Postman / Swagger → Controller → DTO validation → UserService → UserRepository → MongoDB`

The service maps `User` to `UserResponse`, so the password hash is never returned. Successful responses are wrapped in `ApiResponse`; failures are wrapped in `ApiErrorResponse` by `GlobalExceptionHandler`.
