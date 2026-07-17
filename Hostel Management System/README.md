# Smart Hostel Management System

A multi-level approval, QR-based hostel outing control platform — Java 17 + Spring Boot + MySQL + Spring Security (JWT).

Roles: **STUDENT**, **PARENT**, **WARDEN**, **ADMIN**

## Core workflow

```
Student submits outing request
        │
        ▼
Parent approves/rejects  ──(reject)──► Student notified, status = REJECTED
        │ (approve)
        ▼
Warden approves/rejects  ──(reject)──► Student notified, status = REJECTED
        │ (approve)
        ▼
Time-bound QR code generated (4hr validity)
        │
        ▼
Gate scan → outing marked COMPLETED
        │
   (if not returned by expected time)
        ▼
Scheduled job flags status = OVERDUE, alerts parent + all wardens
```

## 1. Setup

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+ running locally

### Configure the database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```
The database `smart_hostel_db` is auto-created on first run (`createDatabaseIfNotExist=true`). Tables are auto-created/updated via `spring.jpa.hibernate.ddl-auto=update`.

### Set a real JWT secret
Also in `application.properties`, replace `jwt.secret` with a long random string before any real deployment:
```bash
openssl rand -base64 64
```

### Run
```bash
mvn spring-boot:run
```
App starts on `http://localhost:8080`.

## 2. Registration order matters

Because a Student links to an existing Parent account:

1. Register the **Parent** first: `POST /api/auth/register` with `"role": "PARENT"`
2. Register the **Student**, referencing the parent's email: `POST /api/auth/register/student`
3. Register **Warden** / **Admin** the same way as Parent, with `"role": "WARDEN"` / `"role": "ADMIN"`

## 3. API Reference

All endpoints except `/api/auth/**` require header:
```
Authorization: Bearer <token>
```

### Auth (public)

| Method | Endpoint | Body |
|---|---|---|
| POST | `/api/auth/register` | `{ name, email, password, phone, role }` — role: PARENT / WARDEN / ADMIN |
| POST | `/api/auth/register/student` | `{ name, email, password, phone, rollNo, roomNo, parentEmail }` |
| POST | `/api/auth/login` | `{ email, password }` → returns JWT |

### Student (`ROLE_STUDENT`)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/student/outings` | Submit a new outing request `{ reason, outTime, expectedReturnTime }` |
| GET | `/api/student/outings` | List own outing requests |
| POST | `/api/student/complaints` | File a complaint `{ subject, description }` |
| GET | `/api/student/complaints` | List own complaints |
| GET | `/api/student/notifications` | List own notifications |

### Parent (`ROLE_PARENT`)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/parent/outings` | List all outings for their linked children |
| POST | `/api/parent/outings/{id}/decision` | `{ approved: true/false, remarks }` |
| GET | `/api/parent/notifications` | List own notifications |

### Warden (`ROLE_WARDEN`)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/warden/outings/pending` | Outings awaiting warden approval |
| GET | `/api/warden/outings` | All outings |
| POST | `/api/warden/outings/{id}/decision` | `{ approved: true/false, remarks }` — approval triggers QR generation |
| POST | `/api/warden/qr/scan/{codeValue}` | Validate + consume QR at the gate, marks outing COMPLETED |
| GET | `/api/warden/qr/{codeValue}/image` | Returns the QR as a PNG image |
| GET | `/api/warden/notifications` | List own notifications |

### Admin (`ROLE_ADMIN`)

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/outings` | All outings, any status |
| GET | `/api/admin/complaints` | All complaints |
| PUT | `/api/admin/complaints/{id}/status` | `{ status, resolutionNotes }` — status: OPEN / IN_PROGRESS / RESOLVED / REJECTED |
| GET | `/api/admin/users` | All registered users |
| GET | `/api/admin/audit-logs` | Full audit trail |

## 4. Database schema (auto-generated tables)

- `users` — all accounts (student/parent/warden/admin), role-tagged
- `students` — links a student's User to their parent's User, roll no, room no
- `outing_requests` — the request + current status
- `approvals` — one row per parent/warden decision, with remarks
- `qr_codes` — token, expiry, used/active/expired status, tied 1:1 to an outing
- `notifications` — per-user in-app alerts
- `complaints` — student-filed complaints + resolution tracking
- `audit_logs` — every state-changing action, who did it, when

## 5. Things to harden before production

- Move `jwt.secret` and DB password to environment variables, not `application.properties`
- Add refresh tokens (current JWT expiry is 24h, hardcoded in `jwt.expiration-ms`)
- Add rate limiting on `/api/auth/login`
- Replace in-app `Notification` table with real push (FCM) or email/SMS if you want alerts outside the app
- Add pagination to list endpoints (`/api/admin/outings`, `/api/warden/outings`, etc.) once data grows
