# Exercise 2 - Employee Management

A Spring Boot REST API for managing employee records in MongoDB. It uses Java 17+, Maven, Spring Data MongoDB, Bean Validation, and Swagger UI.

## 1. Configure MongoDB

### Option A: MongoDB Atlas (recommended for your current setup)
1. Open MongoDB Atlas and make sure your cluster is running.
2. Under **Security → Database Access**, create or confirm a database user.
3. Under **Security → Network Access**, allow your current public IP address.
4. Select **Connect → Drivers → Java** and copy the connection string.
5. Replace the username/password placeholders with your database user's credentials and use `employee_db` as the database name.
6. URL-encode reserved characters in the password (for example `@` becomes `%40`). Do not paste credentials into source files or commit them to Git.

PowerShell (run from the project folder; keep this same terminal open):
```powershell
$env:MONGODB_URI="mongodb+srv://YOUR_USERNAME:YOUR_URL_ENCODED_PASSWORD@YOUR_REAL_CLUSTER.mongodb.net/employee_db?retryWrites=true&w=majority"
mvn spring-boot:run
```
Replace every placeholder with your real Atlas values. Do not use the example URI literally.

### Option B: Local MongoDB
If MongoDB Community Server is installed and running locally, no environment variable is required. The default URI is `mongodb://localhost:27017/employee_db`.

The application reads `MONGODB_URI` when present; otherwise it falls back to local MongoDB. MongoDB creates the database/collection when a document is first saved. Employee documents use the `employees` collection.

## 2. Build and run

From the directory containing `pom.xml`:
```powershell
mvn clean test
mvn spring-boot:run
```
Keep the terminal running while testing. Stop the server with `Ctrl+C`.

## 3. Swagger UI

Open http://localhost:8080/swagger-ui/index.html. OpenAPI JSON is available at http://localhost:8080/v3/api-docs.

## 4. REST endpoints

| Method | URL | Purpose | Expected success |
|---|---|---|---|
| POST | `/api/employees` | Create employee | `201 Created` |
| GET | `/api/employees` | List all employees | `200 OK` |
| GET | `/api/employees/{id}` | Find employee by MongoDB ID | `200 OK` |
| PUT | `/api/employees/{id}` | Update employee | `200 OK` |
| DELETE | `/api/employees/{id}` | Delete employee | `204 No Content` |
| GET | `/api/employees/department/{department}` | Search by department | `200 OK` |

Example request body for POST or PUT:
```json
{
  "name": "Anita Sharma",
  "email": "anita.sharma@example.com",
  "department": "IT",
  "salary": 45000
}
```

Example PowerShell test (Swagger UI is easier for beginners):
```powershell
curl.exe -X POST http://localhost:8080/api/employees -H "Content-Type: application/json" -d '{"name":"Anita Sharma","email":"anita.sharma@example.com","department":"IT","salary":45000}'
curl.exe http://localhost:8080/api/employees
```

## 5. Validation and duplicate emails

- Name, email, and department are required.
- Email must have a valid format.
- Salary must be zero or greater.
- Emails are trimmed and normalized to lowercase before saving.
- Duplicate emails are rejected with `409 Conflict`, including case differences.
- Missing employee IDs return `404 Not Found`.
- Invalid request fields return `400 Bad Request`.

## 6. MongoDB data check

In Atlas, open **Database → Browse Collections → employee_db → employees** after creating an employee. If the database/collection does not appear, make sure the app connected to Atlas and a POST request succeeded.

## Troubleshooting

- **Authentication failed:** use the Atlas *database user*, not the Atlas website login.
- **IP not allowed:** add your current public IP under Atlas Network Access.
- **URI/DNS error:** copy the full Drivers URI and replace all placeholders with your real cluster host and credentials.
- **Password has special characters:** URL-encode them before placing the password in the URI.
- **MONGODB_URI not applied:** set it in the same PowerShell window used to run Maven.
- **Port 8080 already in use:** stop the other app using that port or change `server.port` in `application.properties`.

## Project structure

- `model/Employee.java` — MongoDB employee document and field validation
- `repository/EmployeeRepository.java` — Spring Data MongoDB queries
- `service/EmployeeService.java` — business logic, email normalization and duplicate checks
- `controller/EmployeeController.java` — REST endpoints
- `exception/` — consistent API error handling
- `src/main/resources/application.properties` — MongoDB URI and server configuration
