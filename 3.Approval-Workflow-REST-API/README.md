# Approval Workflow REST API

Spring Boot 3.4.5 + Java 17 + MongoDB Atlas/local MongoDB. This implementation follows the supplied approval-workflow guide and stores exactly two root collections: `users` and `requests`. SLA, decision, user snapshots and history are embedded inside each request document.

## Features
- Safe user read endpoints (never returns `passwordHash`) and activate/deactivate endpoint.
- Create draft, submit, approve, reject, escalate, close, archive and soft-delete requests.
- Status transition validation, reviewer role checks, creator/reviewer snapshots, SLA and embedded history.
- Validation and consistent success/error response bodies.
- Swagger UI at `/swagger-ui/index.html`.

## Requirements
- JDK 17 or newer
- Maven 3.9+
- MongoDB Atlas or local MongoDB

## Configure MongoDB
PowerShell (use your own Atlas URI; never commit it):
```powershell
$env:MONGODB_URI="mongodb+srv://YOUR_USERNAME:YOUR_URL_ENCODED_PASSWORD@YOUR_CLUSTER.mongodb.net/approval_flow_db?retryWrites=true&w=majority"
mvn spring-boot:run
```
The URI environment variable is optional for local development; the default is `mongodb://localhost:27017/approval_flow_db`. The app will use the database `approval_flow_db` and collection names `users` and `requests`.

## Sample data
The guide references `users.json` (7 documents) and `requests.json` (13 documents), but those JSON files were not included with the guide file available for this build. Therefore, no replacement files are presented as the original supplied data. Import your original files through MongoDB Compass into collections `users` and `requests`, preserving Extended JSON `$oid` and `$date` values.

At minimum, `users` should contain active users with roles `USER`, `REVIEWER`, and/or `ADMIN`. Example IDs from the guide include `6744b0a1f1a2b3c4d5e6f004` (Asha Nair, USER) and reviewer/admin IDs should be taken from your actual users data.

## Run
```powershell
mvn clean test
mvn spring-boot:run
```
Open http://localhost:8080/swagger-ui/index.html

## API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/users` | List safe user DTOs |
| GET | `/api/users/{id}` | Get user |
| PATCH | `/api/users/{id}/active?value=true` | Activate/deactivate user |
| POST | `/api/requests` | Create DRAFT |
| GET | `/api/requests` | List non-deleted, non-archived requests |
| GET | `/api/requests/{id}` | Get request |
| GET | `/api/requests/by-user/{userId}` | List requests by creator |
| POST | `/api/requests/{id}/submit` | DRAFT → PENDING; body supplies reviewer |
| POST | `/api/requests/{id}/approve` | PENDING/ESCALATED → APPROVED |
| POST | `/api/requests/{id}/reject` | PENDING/ESCALATED → REJECTED |
| POST | `/api/requests/{id}/escalate?reviewerUserId=...` | Escalate only after SLA due time |
| POST | `/api/requests/{id}/close?userId=...` | Close approved/rejected request |
| POST | `/api/requests/{id}/archive` | Archive request |
| DELETE | `/api/requests/{id}` | Soft-delete request |

## Example create request
```json
{
  "title": "New monitor for design team",
  "description": "A 27-inch monitor for the design workstation.",
  "category": "IT",
  "priority": "MEDIUM",
  "createdByUserId": "6744b0a1f1a2b3c4d5e6f004"
}
```
A successful response is wrapped in `{ "success": true, "message": "Request created", "data": ..., "timestamp": ... }`.

## Workflow notes and limitations
- Request numbers use a UUID-derived suffix to avoid a third counter collection and reduce collision risk while keeping only the two requested collections.
- This project checks role and assigned-reviewer rules in the service layer, but it does not implement login/authentication. In a production deployment, protect the API with Spring Security and derive actor identity from the authenticated principal rather than trusting IDs supplied by the caller.
- Escalation requires the SLA due time to have passed; submission currently sets a three-day SLA.
- Soft-deleted requests are hidden from ordinary reads; they remain in MongoDB for audit purposes.
- `passwordHash` is never included in API responses.
