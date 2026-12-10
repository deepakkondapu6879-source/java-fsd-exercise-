# Exercise 3 - Approval Workflow REST API (Spring Boot + MongoDB)

A Spring Boot REST API for a multi-stage Approval Workflow backed by two MongoDB collections (`users` and `requests`). Built with Java 21, Maven, Spring Web, Spring Data MongoDB, Bean Validation, BCrypt, and Swagger UI.

## 1. Collections and Data Model

- **`users`**: User accounts (`ADMIN`, `REVIEWER`, `USER`), boolean `active` flag, `activeRequestCount`, `passwordHash` (never returned in API responses), timestamps, and `version`.
- **`requests`**: Approval requests (`DRAFT`, `PENDING`, `APPROVED`, `REJECTED`, `ESCALATED`, `CLOSED`) with embedded `createdBy`, `assignedReviewer`, `sla`, `decision`, and `history` subdocuments, plus `archived` and soft-delete (`deleted`) flags.

Sample collections are included in [`data/users.json`](data/users.json) and [`data/requests.json`](data/requests.json).

## 2. Configure MongoDB and Import Sample Data

### Option A: Local MongoDB
Default URI in `src/main/resources/application.properties`:
```properties
spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/approval_flow_db}
```

Import the supplied Extended JSON collections (preserving `$oid` and `$date` wrappers):
```powershell
mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=users --jsonArray --file=data/users.json
mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=requests --jsonArray --file=data/requests.json
```

### Option B: MongoDB Atlas
Set the `MONGODB_URI` environment variable in PowerShell before running:
```powershell
$env:MONGODB_URI="mongodb+srv://YOUR_USERNAME:YOUR_URL_ENCODED_PASSWORD@YOUR_CLUSTER.mongodb.net/approval_flow_db?retryWrites=true&w=majority"
mvn spring-boot:run
```

## 3. Build, Test, and Run

```powershell
mvn clean test
mvn spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui/index.html  
OpenAPI JSON: http://localhost:8080/v3/api-docs

## 4. REST Endpoints

### User APIs (`/api/users`)
| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/users` | List safe user DTOs (optional `?role=&active=`) |
| `GET` | `/api/users/{id}` | Fetch user by ID |
| `POST` | `/api/users` | Create a new user (hashes password with BCrypt) |
| `PATCH` | `/api/users/{id}/active` | Activate or deactivate a user |

### Request APIs (`/api/requests`)
| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/requests` | Create a `DRAFT` request |
| `GET` | `/api/requests` | List, filter (`status`, `priority`, `category`, `archived`), and paginate non-deleted requests |
| `GET` | `/api/requests/{id}` | Fetch non-deleted request details |
| `GET` | `/api/requests/by-user/{userId}` | List non-deleted requests created by a user |
| `GET` | `/api/requests/by-reviewer/{reviewerId}` | List non-deleted requests assigned to a reviewer |
| `PUT` | `/api/requests/{id}` | Update a `DRAFT` request |
| `POST` | `/api/requests/{id}/submit` | Submit `DRAFT` -> `PENDING` (assigns reviewer and SLA) |
| `POST` | `/api/requests/{id}/approve` | Approve a `PENDING` (reviewer/admin) or `ESCALATED` (admin) request |
| `POST` | `/api/requests/{id}/reject` | Reject a `PENDING` or `ESCALATED` request (reason required) |
| `POST` | `/api/requests/{id}/escalate` | Escalate a `PENDING` request (`ESCALATED`, SLA breached) |
| `PATCH` | `/api/requests/{id}/reviewer` | Reassign reviewer on a `PENDING` request (`ADMIN` only) |
| `POST` | `/api/requests/{id}/close` | Close an `APPROVED` or `REJECTED` request |
| `POST` | `/api/requests/{id}/archive` | Archive a `CLOSED` request |
| `DELETE` | `/api/requests/{id}` | Soft-delete a `DRAFT` request |

## 5. Sample Create Request Payload

```json
{
  "title": "New monitor for design team",
  "description": "A 27-inch monitor for the design workstation.",
  "category": "IT",
  "priority": "MEDIUM",
  "createdByUserId": "6744b0a1f1a2b3c4d5e6f004"
}
```
