# Class Module - Postman Testing Guide

This document provides a complete step-by-step guide for testing the Class Management module using Postman. The flow covers from School Admin login to all class management operations.

## Prerequisites
- MySQL server running on localhost:3306 with database `school_management`
- Spring Boot application running on `http://localhost:8081`
- Valid School Admin account created in the system
- Postman application installed

## Base Configuration
- **Base URL**: `http://localhost:8081`
- **Content-Type**: `application/json` (for all POST/PUT requests)
- **Authentication**: JWT Bearer Token (required for all class operations)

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
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "message": "School Admin login successful",
    "userType": "SCHOOL_ADMIN"
}
```

**Action**: Copy the `token` value for use in subsequent requests.

---

## Step 2: Setting Up Postman Collection

### 2.1 Create Collection Variables
1. Create a new Collection named "Class Module Testing"
2. Add Collection Variables:
   - `baseUrl`: `http://localhost:8081`
   - `token`: `[Paste the JWT token from login response]`
   - `sessionId`: `[Will be set after creating/getting session]`
   - `classId`: `[Will be set after creating a class]`

### 2.2 Set Collection Authorization
1. Go to Collection Settings > Authorization
2. Type: `Bearer Token`
3. Token: `{{token}}`

This ensures all requests in the collection automatically include the JWT token.

---

## Step 3: Academic Session Management (Prerequisite)

Before creating classes, you need an active academic session.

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
    "sessionId": "session_12345",
    "schoolId": "school_abc",
    "sessionCode": "2024-25",
    "name": "Academic Year 2024-25",
    "startDate": "2024-04-01",
    "endDate": "2025-03-31",
    "status": "ACTIVE"
}
```

**Action**: Copy the `sessionId` and set it as collection variable `sessionId`.

### 3.2 List Existing Sessions (Alternative)
**Endpoint**: `GET /api/academics/sessions`

**Query Parameters** (optional):
- `status`: `ACTIVE`

**URL**: `{{baseUrl}}/api/academics/sessions?status=ACTIVE`

---

## Step 4: Class Management Operations

### 4.1 Create a New Class
**Endpoint**: `POST /api/school/classes`

**Request Body**:
```json
{
    "sessionId": "{{sessionId}}",
    "name": "Class 10 Science",
    "code": "10-SCI",
    "capacity": 40,
    "description": "Class 10 Science Section with advanced curriculum"
}
```

**Response (201 Created)**:
```json
{
    "classId": "class_67890",
    "schoolId": "school_abc",
    "sessionId": "session_12345",
    "name": "Class 10 Science",
    "code": "10-SCI",
    "capacity": 40,
    "description": "Class 10 Science Section with advanced curriculum",
    "status": "ACTIVE"
}
```

**Action**: Copy the `classId` and set it as collection variable `classId`.

### 4.2 List All Classes for Session
**Endpoint**: `GET /api/school/classes`

**Query Parameters**:
- `sessionId`: `{{sessionId}}`

**URL**: `{{baseUrl}}/api/school/classes?sessionId={{sessionId}}`

**Response (200 OK)**:
```json
[
    {
        "classId": "class_67890",
        "schoolId": "school_abc",
        "sessionId": "session_12345",
        "name": "Class 10 Science",
        "code": "10-SCI",
        "capacity": 40,
        "description": "Class 10 Science Section with advanced curriculum",
        "status": "ACTIVE"
    }
]
```

### 4.3 Get Class by ID
**Endpoint**: `GET /api/school/classes/{classId}`

**URL**: `{{baseUrl}}/api/school/classes/{{classId}}`

**Response (200 OK)**:
```json
{
    "classId": "class_67890",
    "schoolId": "school_abc",
    "sessionId": "session_12345",
    "name": "Class 10 Science",
    "code": "10-SCI",
    "capacity": 40,
    "description": "Class 10 Science Section with advanced curriculum",
    "status": "ACTIVE"
}
```

### 4.4 Update Class Information
**Endpoint**: `PUT /api/school/classes/{classId}`

**URL**: `{{baseUrl}}/api/school/classes/{{classId}}`

**Request Body** (all fields optional):
```json
{
    "name": "Class 10 Advanced Science",
    "code": "10-ADV-SCI",
    "capacity": 35,
    "description": "Class 10 Advanced Science Section with enhanced curriculum",
    "status": "ACTIVE"
}
```

**Response (200 OK)**:
```json
{
    "classId": "class_67890",
    "schoolId": "school_abc",
    "sessionId": "session_12345",
    "name": "Class 10 Advanced Science",
    "code": "10-ADV-SCI",
    "capacity": 35,
    "description": "Class 10 Advanced Science Section with enhanced curriculum",
    "status": "ACTIVE"
}
```

### 4.5 Delete Class
**Endpoint**: `DELETE /api/school/classes/{classId}`

**URL**: `{{baseUrl}}/api/school/classes/{{classId}}`

**Response (204 No Content)**:
- No response body
- Status: 204 indicates successful deletion

---

## Step 5: Postman Collection Structure

### Folder Structure
Create the following folder structure in your Postman collection:

```
📁 Class Module Testing
├── 📁 01 - Authentication
│   └── School Admin Login
├── 📁 02 - Academic Sessions (Prerequisites)
│   ├── Create Academic Session
│   └── List Active Sessions
├── 📁 03 - Class Management
│   ├── Create Class
│   ├── List Classes
│   ├── Get Class by ID
│   ├── Update Class
│   └── Delete Class
└── 📁 04 - Validation Tests
    ├── Create Class (Invalid Data)
    ├── Unauthorized Access Test
    └── Non-existent Class Test
```

### 5.1 Request Templates

#### Authentication Request
```
Name: School Admin Login
Method: POST
URL: {{baseUrl}}/api/auth/school-admin/login
Headers: Content-Type: application/json
Body: [Login JSON from Step 1.1]
Tests: 
  pm.test("Login successful", function () {
    pm.response.to.have.status(200);
    var response = pm.response.json();
    pm.globals.set("token", response.token);
  });
```

#### Create Class Request
```
Name: Create Class
Method: POST
URL: {{baseUrl}}/api/school/classes
Authorization: Bearer {{token}}
Headers: Content-Type: application/json
Body: [Create Class JSON from Step 4.1]
Tests:
  pm.test("Class created successfully", function () {
    pm.response.to.have.status(201);
    var response = pm.response.json();
    pm.globals.set("classId", response.classId);
  });
```

---

## Step 6: Testing Scenarios

### 6.1 Complete Flow Test
1. **Login** → Get JWT token
2. **Create Session** → Get sessionId (if not exists)
3. **Create Class** → Get classId
4. **List Classes** → Verify class appears in list
5. **Get Class** → Verify class details
6. **Update Class** → Modify class information
7. **Get Class** → Verify updates applied
8. **Delete Class** → Remove class
9. **List Classes** → Verify class removed

### 6.2 Error Handling Tests

#### Invalid Session ID
**Test**: Create class with non-existent sessionId
```json
{
    "sessionId": "invalid_session",
    "name": "Test Class",
    "code": "TEST",
    "capacity": 30
}
```
**Expected**: 400 Bad Request or 404 Not Found

#### Missing Required Fields
**Test**: Create class without required fields
```json
{
    "name": "Test Class"
}
```
**Expected**: 400 Bad Request with validation errors

#### Unauthorized Access
**Test**: Access endpoints without JWT token
**Expected**: 401 Unauthorized

#### Invalid Class ID
**Test**: Get/Update/Delete non-existent class
**URL**: `{{baseUrl}}/api/school/classes/invalid_class_id`
**Expected**: 404 Not Found

---

## Step 7: Environment Variables

### Development Environment
```json
{
    "baseUrl": "http://localhost:8081",
    "adminUsername": "school_admin_user",
    "adminPassword": "admin123"
}
```

### Production Environment
```json
{
    "baseUrl": "https://your-production-domain.com",
    "adminUsername": "prod_admin",
    "adminPassword": "secure_password"
}
```

---

## Step 8: Response Status Codes

| Operation | Success Status | Error Status |
|-----------|----------------|--------------|
| Login | 200 OK | 400 Bad Request |
| Create Class | 201 Created | 400 Bad Request |
| List Classes | 200 OK | 401 Unauthorized |
| Get Class | 200 OK | 404 Not Found |
| Update Class | 200 OK | 400/404 |
| Delete Class | 204 No Content | 404 Not Found |

---

## Step 9: Security Considerations

### JWT Token Management
- Token expires after 24 hours (86400000 ms)
- Include `Authorization: Bearer {token}` in all requests
- Store token securely in Postman variables
- Re-authenticate when token expires

### Role-Based Access
- **SCHOOL_ADMIN**: Can create, update, delete classes
- **PLATFORM_ADMIN/SUPER_ADMIN**: Can view classes
- Other roles: No access to class endpoints

---

## Step 10: Troubleshooting

### Common Issues

#### 1. 401 Unauthorized
- **Cause**: Missing or invalid JWT token
- **Solution**: Re-login and update token variable

#### 2. 403 Forbidden
- **Cause**: Insufficient role permissions
- **Solution**: Ensure user has SCHOOL_ADMIN role

#### 3. 404 Not Found
- **Cause**: Invalid classId or sessionId
- **Solution**: Verify IDs exist using list endpoints

#### 4. 400 Bad Request
- **Cause**: Invalid request body or missing required fields
- **Solution**: Check request format against documentation

#### 5. 500 Internal Server Error
- **Cause**: Database connection issues or server problems
- **Solution**: Check application logs and database connectivity

---

## Conclusion

This guide provides a comprehensive testing approach for the Class Management module. Follow the steps sequentially to ensure proper testing of all class operations from authentication through full CRUD operations.

Remember to:
- Always authenticate first and set the JWT token
- Ensure academic sessions exist before creating classes
- Test both success and error scenarios
- Validate response data and status codes
- Clean up test data when appropriate