# Employee Management API

Spring Boot 3.5.7 (Java 21, Maven) REST API for employee management, persisted in **MongoDB** through Spring Data MongoDB. It uses bean validation, global exception handling and Swagger UI, and follows the same structure as the User Registration project.

## Prerequisites
- JDK 21 (to run on JDK 17, change `<java.version>` to `17` in `pom.xml`)
- Maven 3.9+
- A running MongoDB (local on `localhost:27017`, or a MongoDB Atlas cluster)

## Configuration
`src/main/resources/application.properties`
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/employee_management_db
```
For Atlas, use your `mongodb+srv://...` connection string (URL-encode special characters in the password and keep credentials out of source control, e.g. set the `SPRING_DATA_MONGODB_URI` environment variable). The database and the `employees` collection are created on the first write.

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
| POST | `/api/employees` | 201 Created / 400 / 409 |
| GET | `/api/employees` | 200 OK |
| GET | `/api/employees?department=IT` | 200 OK (filtered, case-insensitive) |
| GET | `/api/employees/{id}` | 200 OK / 404 |
| PUT | `/api/employees/{id}` | 200 OK / 400 / 404 / 409 |
| DELETE | `/api/employees/{id}` | 204 No Content / 404 |

`{id}` is the MongoDB document id (a 24-character hex string such as `675a1f2b9c8e7d6a5b4c3d2e`), not a number.

## Employee fields
| Field | Rule |
|---|---|
| firstName, lastName | required, max 50 chars |
| email | required, valid format, unique (case-insensitive) |
| mobileNumber | required, exactly 10 digits |
| department, designation | required, max 50 chars |
| salary | required, greater than 0 |
| joiningDate | required, `yyyy-MM-dd`, not in the future |
| status | `ACTIVE` or `INACTIVE`. New employees are `ACTIVE`; on `PUT` it is optional and the current status is kept when omitted |

Create request:
```json
{
  "firstName": "Priya",
  "lastName": "Sharma",
  "email": "priya.sharma@company.com",
  "mobileNumber": "9876543210",
  "department": "IT",
  "designation": "Software Engineer",
  "salary": 55000,
  "joiningDate": "2024-06-15"
}
```
Update request (same fields plus optional `status`):
```json
{
  "firstName": "Priya",
  "lastName": "Sharma",
  "email": "priya.sharma@company.com",
  "mobileNumber": "9876543210",
  "department": "Engineering",
  "designation": "Senior Engineer",
  "salary": 65000,
  "joiningDate": "2024-06-15",
  "status": "INACTIVE"
}
```

## Project structure
```
employee-management/
├── pom.xml
├── README.md
├── .gitignore
├── docs/
│   ├── MONGODB_GUIDE.md                (MongoDB setup and test walkthrough)
│   └── legacy/BUILD_GUIDE-arraylist.md (original ArrayList-edition guide)
└── src/
    ├── main/
    │   ├── java/com/training/employeemanagement/
    │   │   ├── EmployeeManagementApplication.java
    │   │   ├── model/        Employee, Status
    │   │   ├── repository/   EmployeeRepository
    │   │   ├── dto/          CreateEmployeeRequest, UpdateEmployeeRequest, EmployeeResponse
    │   │   ├── service/      EmployeeService
    │   │   ├── controller/   EmployeeController
    │   │   ├── config/       OpenApiConfig
    │   │   ├── common/       ApiResponse, ApiErrorResponse
    │   │   └── exception/    ResourceNotFoundException, DuplicateEmailException, GlobalExceptionHandler
    │   └── resources/
    │       └── application.properties
    └── test/java/com/training/employeemanagement/service/
        └── EmployeeServiceTest.java
```

## Request flow
`Postman / Swagger → Controller → DTO validation → EmployeeService → EmployeeRepository → MongoDB`

Successful responses are wrapped in `ApiResponse`; failures are wrapped in `ApiErrorResponse` by `GlobalExceptionHandler`.

## MongoDB notes
- `salary` is stored as a MongoDB Decimal128, so it stays an exact decimal and can be compared numerically.
- `joiningDate` is stored as a MongoDB date at midnight in the server's time zone. Compass shows it in UTC, so it may look one day earlier (for example `2024-06-14T18:30:00Z` in India); the API always returns the correct `yyyy-MM-dd`.
