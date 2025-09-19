# Academics Module - Postman Testing Guide

This document provides a complete step-by-step guide for testing the Academics module using Postman. The flow covers School Admin login through Academic Sessions, Homework Management, and Student Transfers.



## Prerequisites
- MySQL server running on localhost:3306 with database `school_management`
- Spring Boot application running on `http://localhost:8081`
- Valid School Admin account created in the system
- Postman application installed
- Basic understanding of academic session workflow

## Base Configuration
- **Base URL**: `http://localhost:8081`
- **Content-Type**: `application/json` (for all POST/PUT requests)
- **Authentication**: JWT Bearer Token (required for all academic operations)

---

## Step 1: School Admin Authentication

### 1.1 School Admin Login
**Endpoint**: `POST /api/auth/school-admin/login`

**Headers**:
```
Content-Type: application/json
```

**Request Body**:
```json
{
    "username": "school_admin_user",
    "password": "admin123"
}
```

**Response (200 OK)**:
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJzY2hvb2xfYWRtaW4iLCJyb2xlIjoiU0NIT09MX0FETUlOIiwic2Nob29sSWQiOiJzY2hvb2xfYWJjIiwidXNlcklkIjoidXNlcl8xMjM0NSIsImlhdCI6MTcyNjY2NjgwMCwiZXhwIjoxNzI2NzUzMjAwfQ...",
    "message": "School Admin login successful",
    "userType": "SCHOOL_ADMIN"
}
```

**Action**: Copy the `token` value for use in subsequent requests.

---

## Step 2: Setting Up Postman Collection

### 2.1 Create Collection Variables
1. Create a new Collection named "Academics Module Testing"
2. Add Collection Variables:
   - `baseUrl`: `http://localhost:8081`
   - `token`: `[Paste the JWT token from login response]`
   - `sessionId`: `[Will be set after creating session]`
   - `classId`: `[Sample: CLASS_10]`
   - `sectionId`: `[Sample: A]`
   - `subjectId`: `[Sample: MATHEMATICS]`
   - `homeworkId`: `[Will be set after creating homework]`
   - `studentId`: `[Sample: STU_001]`
   - `teacherId`: `[Will be set from token]`
   - `submissionId`: `[Will be set after homework submission]`

### 2.2 Set Collection Authorization
1. Go to Collection Settings > Authorization
2. Type: `Bearer Token`
3. Token: `{{token}}`

This ensures all requests in the collection automatically include the JWT token.

---

## Step 3: Academic Session Management

Academic sessions are the foundation for all academic activities.

### 3.1 Create Academic Session
**Endpoint**: `POST /api/academics/sessions`

**Request Body**:
```json
{
    "sessionCode": "2024-25",
    "name": "Academic Year 2024-25",
    "startDate": "2024-04-01",
    "endDate": "2025-03-31"
}
```

**Response (200 OK)**:
```json
{
    "sessionId": "session_2024_25_001",
    "schoolId": "school_abc",
    "sessionCode": "2024-25",
    "name": "Academic Year 2024-25",
    "startDate": "2024-04-01",
    "endDate": "2025-03-31",
    "status": "ACTIVE"
}
```

**Postman Test Script**:
```javascript
pm.test("Session created successfully", function () {
    pm.response.to.have.status(200);
    var response = pm.response.json();
    pm.collectionVariables.set("sessionId", response.sessionId);
});
```

### 3.2 List Active Sessions
**Endpoint**: `GET /api/academics/sessions`

**Query Parameters** (optional):
- `status`: `ACTIVE`

**URL**: `{{baseUrl}}/api/academics/sessions?status=ACTIVE`

**Response (200 OK)**:
```json
[
    {
        "sessionId": "session_2024_25_001",
        "schoolId": "school_abc",
        "sessionCode": "2024-25",
        "name": "Academic Year 2024-25",
        "startDate": "2024-04-01",
        "endDate": "2025-03-31",
        "status": "ACTIVE"
    }
]
```

### 3.3 Get Session by ID
**Endpoint**: `GET /api/academics/sessions/{sessionId}`

**URL**: `{{baseUrl}}/api/academics/sessions/{{sessionId}}`

### 3.4 Update Session
**Endpoint**: `PUT /api/academics/sessions/{sessionId}`

**URL**: `{{baseUrl}}/api/academics/sessions/{{sessionId}}`

**Request Body** (all fields optional):
```json
{
    "name": "Academic Year 2024-2025 (Updated)",
    "startDate": "2024-04-01",
    "endDate": "2025-03-31",
    "status": "ACTIVE"
}
```

### 3.5 Archive Session
**Endpoint**: `POST /api/academics/sessions/{sessionId}/archive`

**URL**: `{{baseUrl}}/api/academics/sessions/{{sessionId}}/archive`

**Response**: 200 OK (no body)

### 3.6 Delete Session
**Endpoint**: `DELETE /api/academics/sessions/{sessionId}`

**URL**: `{{baseUrl}}/api/academics/sessions/{{sessionId}}`

**Response**: 204 No Content

---

## Step 4: Homework Management

### 4.1 Assign Homework (Teacher/Admin)
**Endpoint**: `POST /api/academics/homework`

**Request Body**:
```json
{
    "sessionId": "{{sessionId}}",
    "classId": "{{classId}}",
    "sectionId": "{{sectionId}}",
    "subjectId": "{{subjectId}}",
    "title": "Linear Equations Worksheet",
    "description": "Solve all problems from Chapter 3, Questions 1-15. Show all working steps clearly.",
    "dueDate": "2024-09-25"
}
```

**Response (200 OK)**:
```json
{
    "homeworkId": "hw_math_001",
    "schoolId": "school_abc",
    "sessionId": "session_2024_25_001",
    "classId": "CLASS_10",
    "sectionId": "A",
    "subjectId": "MATHEMATICS",
    "teacherId": "teacher_001",
    "title": "Linear Equations Worksheet",
    "description": "Solve all problems from Chapter 3, Questions 1-15. Show all working steps clearly.",
    "dueDate": "2024-09-25",
    "status": "ASSIGNED"
}
```

**Postman Test Script**:
```javascript
pm.test("Homework assigned successfully", function () {
    pm.response.to.have.status(200);
    var response = pm.response.json();
    pm.collectionVariables.set("homeworkId", response.homeworkId);
});
```

### 4.2 Update Homework
**Endpoint**: `PUT /api/academics/homework/{homeworkId}`

**URL**: `{{baseUrl}}/api/academics/homework/{{homeworkId}}`

**Request Body** (all fields optional):
```json
{
    "title": "Linear Equations and Inequalities Worksheet",
    "description": "Solve all problems from Chapter 3, Questions 1-20. Include graphical solutions for inequalities.",
    "dueDate": "2024-09-27",
    "status": "ASSIGNED"
}
```

### 4.3 Close Homework
**Endpoint**: `POST /api/academics/homework/{homeworkId}/close`

**URL**: `{{baseUrl}}/api/academics/homework/{{homeworkId}}/close`

**Response**: 200 OK (no body)

### 4.4 List Homework by Date Range
**Endpoint**: `GET /api/academics/homework`

**Query Parameters** (optional):
- `start`: `2024-09-01` (default: 7 days ago)
- `end`: `2024-09-30` (default: 7 days from now)

**URL**: `{{baseUrl}}/api/academics/homework?start=2024-09-01&end=2024-09-30`

### 4.5 List Homework for Class/Section
**Endpoint**: `GET /api/academics/homework/class/{classId}/section/{sectionId}`

**URL**: `{{baseUrl}}/api/academics/homework/class/{{classId}}/section/{{sectionId}}`

### 4.6 List Homework for Teacher
**Endpoint**: `GET /api/academics/homework/teacher/{teacherId}`

**URL**: `{{baseUrl}}/api/academics/homework/teacher/{{teacherId}}`

---

## Step 5: Homework Submissions

### 5.1 Submit Homework (Student)
**Endpoint**: `POST /api/academics/homework/submit`

**Request Body**:
```json
{
    "homeworkId": "{{homeworkId}}",
    "studentId": "{{studentId}}",
    "attachmentUrl": "https://example.com/student-work/math-homework-001.pdf",
    "notes": "Completed all questions. Had difficulty with question 12, please review."
}
```

**Response (200 OK)**:
```json
{
    "submissionId": "sub_hw_001",
    "schoolId": "school_abc",
    "homeworkId": "hw_math_001",
    "studentId": "STU_001",
    "attachmentUrl": "https://example.com/student-work/math-homework-001.pdf",
    "notes": "Completed all questions. Had difficulty with question 12, please review.",
    "status": "SUBMITTED",
    "submittedAt": "2024-09-20T10:30:00",
    "gradedBy": null,
    "grade": null,
    "feedback": null
}
```

**Postman Test Script**:
```javascript
pm.test("Homework submitted successfully", function () {
    pm.response.to.have.status(200);
    var response = pm.response.json();
    pm.collectionVariables.set("submissionId", response.submissionId);
});
```

### 5.2 Review Submission (Teacher/Admin)
**Endpoint**: `POST /api/academics/homework/submissions/{submissionId}/review`

**URL**: `{{baseUrl}}/api/academics/homework/submissions/{{submissionId}}/review`

**Request Body**:
```json
{
    "grade": "A-",
    "feedback": "Excellent work overall! Your solutions are clear and well-organized. For question 12, remember to check your solution by substituting back into the original equation.",
    "status": "REVIEWED"
}
```

**Response (200 OK)**:
```json
{
    "submissionId": "sub_hw_001",
    "schoolId": "school_abc",
    "homeworkId": "hw_math_001",
    "studentId": "STU_001",
    "attachmentUrl": "https://example.com/student-work/math-homework-001.pdf",
    "notes": "Completed all questions. Had difficulty with question 12, please review.",
    "status": "REVIEWED",
    "submittedAt": "2024-09-20T10:30:00",
    "gradedBy": "teacher_001",
    "grade": "A-",
    "feedback": "Excellent work overall! Your solutions are clear and well-organized. For question 12, remember to check your solution by substituting back into the original equation.",
    "reviewedAt": "2024-09-21T14:15:00"
}
```

### 5.3 List Submissions for Homework
**Endpoint**: `GET /api/academics/homework/{homeworkId}/submissions`

**URL**: `{{baseUrl}}/api/academics/homework/{{homeworkId}}/submissions`

---

## Step 6: Student Transfers

### 6.1 Transfer Single Student
**Endpoint**: `POST /api/academics/transfers`

**Request Body**:
```json
{
    "studentId": "STU_001",
    "fromSessionId": "session_2023_24_001",
    "toSessionId": "{{sessionId}}",
    "fromClassId": "CLASS_9",
    "fromSectionId": "A",
    "toClassId": "CLASS_10",
    "toSectionId": "A",
    "type": "PROMOTION",
    "remarks": "Promoted to next class with good academic performance"
}
```

**Response (200 OK)**:
```json
{
    "transferId": "transfer_001",
    "schoolId": "school_abc",
    "studentId": "STU_001",
    "fromSessionId": "session_2023_24_001",
    "toSessionId": "session_2024_25_001",
    "fromClassId": "CLASS_9",
    "fromSectionId": "A",
    "toClassId": "CLASS_10",
    "toSectionId": "A",
    "type": "PROMOTION",
    "remarks": "Promoted to next class with good academic performance",
    "performedBy": "admin_001",
    "transferDate": "2024-04-01T09:00:00"
}
```

### 6.2 Bulk Promotion
**Endpoint**: `POST /api/academics/transfers/bulk-promotion`

**Request Body**:
```json
{
    "fromSessionId": "session_2023_24_001",
    "toSessionId": "{{sessionId}}",
    "fromClassId": "CLASS_9",
    "fromSectionId": "A",
    "toClassId": "CLASS_10",
    "toSectionId": "A",
    "studentIds": ["STU_001", "STU_002", "STU_003", "STU_004", "STU_005"],
    "remarks": "Annual promotion for academic year 2024-25"
}
```

**Response (200 OK)**:
```json
[
    {
        "transferId": "transfer_001",
        "schoolId": "school_abc",
        "studentId": "STU_001",
        "fromSessionId": "session_2023_24_001",
        "toSessionId": "session_2024_25_001",
        "fromClassId": "CLASS_9",
        "fromSectionId": "A",
        "toClassId": "CLASS_10",
        "toSectionId": "A",
        "type": "PROMOTION",
        "remarks": "Annual promotion for academic year 2024-25",
        "performedBy": "admin_001",
        "transferDate": "2024-04-01T09:00:00"
    },
    {
        "transferId": "transfer_002",
        "schoolId": "school_abc",
        "studentId": "STU_002",
        "fromSessionId": "session_2023_24_001",
        "toSessionId": "session_2024_25_001",
        "fromClassId": "CLASS_9",
        "fromSectionId": "A",
        "toClassId": "CLASS_10",
        "toSectionId": "A",
        "type": "PROMOTION",
        "remarks": "Annual promotion for academic year 2024-25",
        "performedBy": "admin_001",
        "transferDate": "2024-04-01T09:00:00"
    }
]
```

### 6.3 Student Transfer History
**Endpoint**: `GET /api/academics/transfers/students/{studentId}`

**URL**: `{{baseUrl}}/api/academics/transfers/students/{{studentId}}`

---

## Step 7: Complete Testing Flow

### 7.1 Sequential Testing Steps
1. **Authenticate** as School Admin
2. **Create Academic Session** (2024-25)
3. **List Sessions** to verify creation
4. **Create Homework Assignment** for Class 10-A Mathematics
5. **List Homework** by date range
6. **Submit Homework** as a student
7. **Review Submission** as teacher
8. **List Submissions** for the homework
9. **Transfer Single Student** from Class 9 to Class 10
10. **Perform Bulk Promotion** for multiple students
11. **View Transfer History** for a student
12. **Update Session** information
13. **Archive Session** (if needed)

### 7.2 Postman Collection Structure
```
📁 Academics Module Testing
├── 📁 01 - Authentication
│   └── School Admin Login
├── 📁 02 - Academic Sessions
│   ├── Create Academic Session
│   ├── List Active Sessions
│   ├── Get Session by ID
│   ├── Update Session
│   ├── Archive Session
│   └── Delete Session
├── 📁 03 - Homework Management
│   ├── Assign Homework
│   ├── Update Homework
│   ├── Close Homework
│   ├── List Homework (Date Range)
│   ├── List Homework (Class/Section)
│   └── List Homework (Teacher)
├── 📁 04 - Homework Submissions
│   ├── Submit Homework
│   ├── Review Submission
│   └── List Submissions
├── 📁 05 - Student Transfers
│   ├── Transfer Single Student
│   ├── Bulk Promotion
│   └── Student Transfer History
└── 📁 06 - Error Testing
    ├── Invalid Session Tests
    ├── Unauthorized Access Tests
    └── Data Validation Tests
```

---

## Step 8: Error Handling and Validation Tests

### 8.1 Invalid Session Tests
#### Test: Create homework with invalid sessionId
```json
{
    "sessionId": "invalid_session_id",
    "classId": "CLASS_10",
    "sectionId": "A",
    "subjectId": "MATHEMATICS",
    "title": "Test Homework",
    "dueDate": "2024-09-25"
}
```
**Expected**: 400 Bad Request or 404 Not Found

### 8.2 Data Validation Tests
#### Test: Missing required fields
```json
{
    "sessionId": "{{sessionId}}",
    "title": "Incomplete Homework"
}
```
**Expected**: 400 Bad Request with validation errors

#### Test: Invalid date format
```json
{
    "sessionId": "{{sessionId}}",
    "classId": "CLASS_10",
    "sectionId": "A",
    "subjectId": "MATHEMATICS",
    "title": "Test Homework",
    "dueDate": "invalid-date"
}
```
**Expected**: 400 Bad Request

### 8.3 Permission Tests
#### Test: Access without authentication
Remove the Authorization header and try any endpoint
**Expected**: 401 Unauthorized

#### Test: Access with wrong role
Use a token from a different role (e.g., STUDENT)
**Expected**: 403 Forbidden

---

## Step 9: Environment Setup

### 9.1 Development Environment Variables
```json
{
    "baseUrl": "http://localhost:8081",
    "adminUsername": "school_admin_user",
    "adminPassword": "admin123",
    "classId": "CLASS_10",
    "sectionId": "A",
    "subjectId": "MATHEMATICS",
    "studentId": "STU_001",
    "teacherId": "TEACHER_001"
}
```

### 9.2 Pre-request Scripts
Add this to Collection Pre-request Script to auto-refresh token if needed:
```javascript
// Check if token is about to expire
const token = pm.collectionVariables.get("token");
if (!token) {
    console.log("No token found, need to login first");
}
```

### 9.3 Test Scripts
Add this to Collection Tests for common validations:
```javascript
pm.test("Response time is less than 2000ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(2000);
});

pm.test("Response has proper content type", function () {
    pm.expect(pm.response.headers.get("Content-Type")).to.include("application/json");
});
```

---

## Step 10: Response Status Codes Reference

| Operation | Success Status | Error Status | Description |
|-----------|----------------|--------------|-------------|
| Login | 200 OK | 400 Bad Request | Authentication |
| Create Session | 200 OK | 400 Bad Request | Session creation |
| List Sessions | 200 OK | 401 Unauthorized | Session retrieval |
| Assign Homework | 200 OK | 400/404 | Homework creation |
| Submit Homework | 200 OK | 400/404 | Student submission |
| Review Submission | 200 OK | 400/404 | Teacher review |
| Transfer Student | 200 OK | 400/404 | Student transfer |
| Bulk Promotion | 200 OK | 400/404 | Multiple transfers |
| Update Session | 200 OK | 400/404 | Session modification |
| Archive Session | 200 OK | 404 Not Found | Session archival |
| Delete Session | 204 No Content | 404 Not Found | Session deletion |

---

## Step 11: Advanced Testing Scenarios

### 11.1 Workflow Testing
#### Complete Homework Lifecycle
1. Create Session → Create Homework → Submit → Review → Close
2. Verify status changes at each step
3. Test edge cases (late submissions, multiple reviews)

#### Academic Year Transition
1. Create new session
2. Perform bulk promotions
3. Archive old session
4. Verify data integrity

### 11.2 Performance Testing
#### Load Testing Scenarios
1. **Bulk Operations**: Test bulk promotion with 100+ students
2. **Concurrent Access**: Multiple teachers assigning homework simultaneously
3. **Large Data Sets**: List operations with many homework assignments

### 11.3 Integration Testing
#### Cross-Module Dependencies
1. **Sessions ↔ Classes**: Verify session-class relationships
2. **Homework ↔ Students**: Test student-homework associations
3. **Transfers ↔ Enrollment**: Validate transfer impact on enrollment

---

## Conclusion

This comprehensive guide covers all aspects of testing the Academics module using Postman. The structured approach ensures:

1. **Complete Coverage**: All endpoints are tested with valid data
2. **Error Scenarios**: Invalid inputs and edge cases are validated
3. **Security Testing**: Authentication and authorization are verified
4. **Integration**: Cross-module dependencies are tested
5. **Workflows**: End-to-end business processes are validated

**Best Practices**:
- Always authenticate before testing endpoints
- Use collection variables for reusable data
- Implement proper error handling tests
- Validate response formats and status codes
- Clean up test data when appropriate
- Test both individual operations and complete workflows

This documentation serves as both a testing guide and API reference for the Academics module, ensuring reliable and comprehensive testing coverage.