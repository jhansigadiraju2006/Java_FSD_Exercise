# MongoDB Guide – Employee Management

## 1. Start MongoDB
- **Local:** install MongoDB Community Server (as a Windows service). Check with `Get-Service -Name MongoDB`; it should be `Running`.
- **Atlas:** create a free M0 cluster, add a database user and your IP under Network Access, then put the `mongodb+srv://...` string in `application.properties`.

## 2. How the connection works
`spring.data.mongodb.uri` is read by Spring Boot, which configures the MongoDB client. Spring Data then creates the `EmployeeRepository` bean (no implementation class is written) and constructor injection supplies it to `EmployeeService`.

```
Controller → EmployeeService → EmployeeRepository → Spring Data MongoDB → MongoDB
```

## 3. Run
Run from the folder that contains `pom.xml`:
```bash
mvn clean install
mvn spring-boot:run
```

## 4. Test in this order (Swagger UI: http://localhost:8080/swagger-ui/index.html)
1. `POST /api/employees` with the sample body from the README → **201**. Copy the returned `id`.
2. `GET /api/employees` → **200**, and `GET /api/employees?department=IT` for the filter.
3. `GET /api/employees/{id}` with the copied id → **200**.
4. `PUT /api/employees/{id}` → **200**. Add `"status": "INACTIVE"` to deactivate.
5. `DELETE /api/employees/{id}` → **204**; repeating `GET /api/employees/{id}` then gives **404**.

Ids are MongoDB ObjectIds, so `/api/employees/1` always returns 404.

## 5. Negative tests
| Case | Expected |
|---|---|
| Same email twice | 409 |
| Invalid email / missing first name | 400 |
| Mobile number not exactly 10 digits | 400 |
| Salary 0 or negative | 400 |
| Future `joiningDate` | 400 |
| `joiningDate` not in `yyyy-MM-dd` | 400 |
| `status` other than ACTIVE / INACTIVE | 400 |
| Unknown id on GET / PUT / DELETE | 404 |

## 6. See the data in Compass
Connect to `mongodb://localhost:27017`, then open `employee_management_db` → `employees`. The database appears after the first employee is saved.
