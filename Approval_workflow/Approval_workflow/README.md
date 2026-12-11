# Approval Workflow REST API

Spring Boot 3.3 · Java 21 · Maven · MongoDB (two collections: `users`, `requests`).
Built from the T.I.M.E. "Approval Workflow — Two MongoDB Collections" guide.

## Run

1. Start MongoDB (`mongodb://localhost:27017`) or set `MONGODB_URI` for Atlas.
2. Import your supplied files (keep the `$oid` / `$date` wrappers):
   ```
   mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=users    --jsonArray --file=users.json
   mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=requests --jsonArray --file=requests.json
   ```
   `sample-data/` holds a small stand-in set (4 users, 3 requests) if you want to try the API first.
3. `mvn spring-boot:run` → http://localhost:8080
4. Use `api-tests.http` to exercise every endpoint, including the negative cases.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/users` | List users (no `passwordHash`) |
| GET | `/api/users/{id}` | Fetch user |
| PATCH | `/api/users/{id}/active` | Activate / deactivate (`{"active": true}`) |
| POST | `/api/requests` | Create DRAFT |
| GET | `/api/requests?status=&category=&priority=&includeArchived=&page=&size=` | Filter + paginate (deleted always hidden) |
| GET | `/api/requests/{id}` | Details |
| GET | `/api/requests/by-user/{userId}` | A user's requests |
| POST | `/api/requests/{id}/submit` | DRAFT → PENDING (assigns reviewer + SLA) |
| POST | `/api/requests/{id}/approve` · `/reject` | PENDING/ESCALATED → APPROVED/REJECTED |
| POST | `/api/requests/{id}/escalate` | PENDING → ESCALATED (only after SLA due) |
| POST | `/api/requests/{id}/close` | APPROVED/REJECTED → CLOSED |
| POST | `/api/requests/{id}/archive` | CLOSED → archived |
| DELETE | `/api/requests/{id}?actorUserId=` | Soft delete |

Success → `ApiResponse<T>`; errors → `ApiErrorResponse` with 400 / 403 / 404 / 409 / 500.

## Design decisions (where the guide left room)

- **Request numbers** (`REQ-2026-000014`): atomic in-memory counter seeded from the highest stored
  number, backed by the unique index on `requestNo` with automatic retry. No third collection is used.
- **SLA window** by priority: CRITICAL 4h, HIGH 24h, MEDIUM 48h, LOW 72h (`RequestPriority`).
- **Reviewer assignment** on submit: the active REVIEWER with the lowest `activeRequestCount`.
- **`activeRequestCount`**: +1 on submit, −1 on approve/reject, via atomic `$inc` (never below 0).
  No transaction is used, so a crash between the two writes could leave the count off by one.
- **Authorization**: the guide has no login layer, so the acting user's id travels in the body and is
  checked in `RequestService` (rules are listed in its Javadoc). Replace with Spring Security + JWT
  when you add authentication. Confirm these rules with your trainer's policy.
- `version` uses `@Version` (optimistic locking); a stale write returns 409.
