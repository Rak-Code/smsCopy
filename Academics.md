## Academics Module

This document describes the Academics module (Homework, Sessions, and Student Transfers) and provides a step-by-step Postman guide with URLs and JSON payloads for testing.

### Prerequisites
- JWT authentication is required for all endpoints.
- All Academics endpoints require SCHOOL_ADMIN role (token must be a School Admin JWT).
- Include header: `Authorization: Bearer <JWT>` in all requests below.

### SCHOOL_ADMIN Login (Get JWT First)
- Method: `POST`
- URL: `/api/auth/school-admin/login`
- Body:
```json
{
  "username": "<school_admin_username>",
  "password": "<password>"
}
```
- Response 200:
```json
{
  "token": "<JWT>",
  "message": "School Admin login successful",
  "userType": "SCHOOL_ADMIN"
}
```
- Copy the `token` and use it in the `Authorization: Bearer <token>` header for all requests below.

### Roles and Access
- Academics endpoints are restricted to SCHOOL_ADMIN only (as configured in security). Use School Admin JWT.

### Multi-tenancy
- All data is scoped by `schoolId`. For School Admin JWTs, `schoolId` is derived from the token. For testing, you may include `schoolId` in requests; the service will default to token school if not provided.

### Base URL
- Local default: `http://localhost:8081`

---

## 1) Academic Sessions

Base path: `/api/academics/sessions`

#### Create Session
- Method: `POST`
- URL: `/api/academics/sessions`
- Body:
```json
{
  "sessionCode": "2025-26",
  "name": "AY 2025-26",
  "startDate": "2025-04-01",
  "endDate": "2026-03-31"
}
```
- Response 200:
```json
{
  "sessionId": "<generated>",
  "schoolId": "<derived from token or request>",
  "sessionCode": "2025-26",
  "name": "AY 2025-26",
  "startDate": "2025-04-01",
  "endDate": "2026-03-31",
  "status": "ACTIVE"
}
```

#### Update Session
- Method: `PUT`
- URL: `/api/academics/sessions/{sessionId}`
- Body (any subset):
```json
{
  "name": "AY 2025-2026",
  "startDate": "2025-04-01",
  "endDate": "2026-03-31",
  "status": "ACTIVE"
}
```

#### Archive Session
- Method: `POST`
- URL: `/api/academics/sessions/{sessionId}/archive`
- Response: 200 (no body)

#### Delete Session
- Method: `DELETE`
- URL: `/api/academics/sessions/{sessionId}`
- Response: 204

#### Get Session by ID
- Method: `GET`
- URL: `/api/academics/sessions/{sessionId}`

#### List Sessions (optional status filter)
- Method: `GET`
- URL: `/api/academics/sessions?status=ACTIVE`

---

## 2) Homework Management

Base path: `/api/academics/homework`

#### Assign Homework (Teacher/Admin)
- Method: `POST`
- URL: `/api/academics/homework`
- Body:
```json
{
  "sessionId": "<SESSION_ID>",
  "classId": "CLASS_5",
  "sectionId": "A",
  "subjectId": "MATH",
  "title": "Fractions Worksheet",
  "description": "Solve Q1–Q10",
  "dueDate": "2025-09-20"
}
```
- Response 200:
```json
{
  "homeworkId": "<generated>",
  "schoolId": "<derived>",
  "sessionId": "<SESSION_ID>",
  "classId": "CLASS_5",
  "sectionId": "A",
  "subjectId": "MATH",
  "teacherId": "<from token>",
  "title": "Fractions Worksheet",
  "description": "Solve Q1–Q10",
  "dueDate": "2025-09-20",
  "status": "ASSIGNED"
}
```

#### Update Homework (Teacher/Admin)
- Method: `PUT`
- URL: `/api/academics/homework/{homeworkId}`
- Body (any subset):
```json
{
  "title": "Fractions Worksheet - Set 2",
  "description": "Solve Q1–Q20",
  "dueDate": "2025-09-22",
  "status": "ASSIGNED"
}
```

#### Close Homework (Teacher/Admin)
- Method: `POST`
- URL: `/api/academics/homework/{homeworkId}/close`
- Response: 200

#### List Homework by Date Range
- Method: `GET`
- URL: `/api/academics/homework?start=2025-09-10&end=2025-09-25`

#### List Homework for Class/Section
- Method: `GET`
- URL: `/api/academics/homework/class/CLASS_5/section/A`

#### List Homework for Teacher
- Method: `GET`
- URL: `/api/academics/homework/teacher/{teacherId}`

#### Submit Homework (Student)
- Method: `POST`
- URL: `/api/academics/homework/submit`
- Body:
```json
{
  "homeworkId": "<HOMEWORK_ID>",
  "studentId": "STU_1234",
  "attachmentUrl": "https://files.example.com/mock.pdf",
  "notes": "Completed"
}
```
- Response 200:
```json
{
  "submissionId": "<generated>",
  "schoolId": "<derived>",
  "homeworkId": "<HOMEWORK_ID>",
  "studentId": "STU_1234",
  "attachmentUrl": "https://files.example.com/mock.pdf",
  "notes": "Completed",
  "status": "SUBMITTED",
  "gradedBy": null,
  "grade": null,
  "feedback": null
}
```

#### Review Submission (Teacher/Admin)
- Method: `POST`
- URL: `/api/academics/homework/submissions/{submissionId}/review`
- Body:
```json
{
  "grade": "A",
  "feedback": "Great work!",
  "status": "REVIEWED"
}
```

#### List Submissions for Homework (Teacher/Admin)
- Method: `GET`
- URL: `/api/academics/homework/{homeworkId}/submissions`

---

## 3) Student Transfers

Base path: `/api/academics/transfers`

#### Transfer One Student (Admin)
- Method: `POST`
- URL: `/api/academics/transfers`
- Body:
```json
{
  "studentId": "STU_1234",
  "fromSessionId": "SESSION_24_25",
  "toSessionId": "SESSION_25_26",
  "fromClassId": "CLASS_5",
  "fromSectionId": "A",
  "toClassId": "CLASS_6",
  "toSectionId": "A",
  "type": "PROMOTION",
  "remarks": "Pass"
}
```
- Response 200:
```json
{
  "transferId": "<generated>",
  "schoolId": "<derived>",
  "studentId": "STU_1234",
  "fromSessionId": "SESSION_24_25",
  "toSessionId": "SESSION_25_26",
  "fromClassId": "CLASS_5",
  "fromSectionId": "A",
  "toClassId": "CLASS_6",
  "toSectionId": "A",
  "type": "PROMOTION",
  "remarks": "Pass",
  "performedBy": "<userId>"
}
```

#### Bulk Promotion (Admin)
- Method: `POST`
- URL: `/api/academics/transfers/bulk-promotion`
- Body:
```json
{
  "fromSessionId": "SESSION_24_25",
  "toSessionId": "SESSION_25_26",
  "fromClassId": "CLASS_5",
  "fromSectionId": "A",
  "toClassId": "CLASS_6",
  "toSectionId": "A",
  "studentIds": ["STU_1", "STU_2", "STU_3"],
  "remarks": "Annual promotion"
}
```

#### Student Transfer History (Admin/Teacher)
- Method: `GET`
- URL: `/api/academics/transfers/students/{studentId}`

---

## Postman Step-by-Step Guide

0. Login as SCHOOL_ADMIN and set token variable
   - Request: `POST {{baseUrl}}/api/auth/school-admin/login`
   - Body (raw JSON):
```json
{
  "username": "<school_admin_username>",
  "password": "<password>"
}
```
   - Copy the `token` from response and set Collection variable `token`.

1. Create a new Collection "Academics" with the following Auth header in a Collection-level Header:
   - Key: `Authorization`
   - Value: `Bearer {{token}}`
   - Create a Collection variable `token` and paste your JWT value there.

2. Folder: Sessions
   - Request: Create Session
     - POST `{{baseUrl}}/api/academics/sessions`
     - Body (raw JSON): use the Create Session sample above
   - Request: List Sessions
     - GET `{{baseUrl}}/api/academics/sessions?status=ACTIVE`
   - Request: Get Session
     - GET `{{baseUrl}}/api/academics/sessions/{{sessionId}}`
   - Request: Update Session
     - PUT `{{baseUrl}}/api/academics/sessions/{{sessionId}}`
   - Request: Archive Session
     - POST `{{baseUrl}}/api/academics/sessions/{{sessionId}}/archive`
   - Request: Delete Session
     - DELETE `{{baseUrl}}/api/academics/sessions/{{sessionId}}`

3. Folder: Homework
   - Request: Assign Homework
     - POST `{{baseUrl}}/api/academics/homework`
     - Body: use Assign Homework sample
   - Request: Update Homework
     - PUT `{{baseUrl}}/api/academics/homework/{{homeworkId}}`
   - Request: Close Homework
     - POST `{{baseUrl}}/api/academics/homework/{{homeworkId}}/close`
   - Request: List Homework (Date Range)
     - GET `{{baseUrl}}/api/academics/homework?start={{start}}&end={{end}}`
   - Request: List Homework for Class
     - GET `{{baseUrl}}/api/academics/homework/class/{{classId}}/section/{{sectionId}}`
   - Request: List Homework for Teacher
     - GET `{{baseUrl}}/api/academics/homework/teacher/{{teacherId}}`
   - Request: Submit Homework (student)
     - POST `{{baseUrl}}/api/academics/homework/submit`
     - Body: use Submit Homework sample
   - Request: Review Submission (teacher/admin)
     - POST `{{baseUrl}}/api/academics/homework/submissions/{{submissionId}}/review`
     - Body: use Review Submission sample
   - Request: List Submissions
     - GET `{{baseUrl}}/api/academics/homework/{{homeworkId}}/submissions`

4. Folder: Transfers
   - Request: Transfer One Student
     - POST `{{baseUrl}}/api/academics/transfers`
     - Body: use Transfer One Student sample
   - Request: Bulk Promotion
     - POST `{{baseUrl}}/api/academics/transfers/bulk-promotion`
     - Body: use Bulk Promotion sample
   - Request: Student Transfer History
     - GET `{{baseUrl}}/api/academics/transfers/students/{{studentId}}`

5. Collection Variables (suggested):
```json
{
  "baseUrl": "http://localhost:8080",
  "token": "<JWT>",
  "sessionId": "<SESSION_ID>",
  "homeworkId": "<HOMEWORK_ID>",
  "submissionId": "<SUBMISSION_ID>",
  "classId": "CLASS_5",
  "sectionId": "A",
  "teacherId": "<TEACHER_ID>",
  "studentId": "STU_1234",
  "start": "2025-09-10",
  "end": "2025-09-25"
}
```

### Notes
- IDs like `classId`, `sectionId`, `subjectId`, `studentId`, `teacherId` are treated as soft references, so you can use dummy strings for testing.
- SMS/WhatsApp and file storage are mocked (no external calls). `attachmentUrl` is accepted as a string.
- If you test as SUPER_ADMIN/PLATFORM_ADMIN, include `schoolId` in the body to target a school; otherwise School Admin JWT provides it.


