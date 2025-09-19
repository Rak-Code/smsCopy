# Schools API Documentation

## Overview
This document provides comprehensive API documentation for the Schools management system. All endpoints require authentication and proper admin roles.

## Base URL
```
http://localhost:8081/api/schools
```

## Authentication
All endpoints require JWT Bearer token authentication.

### Headers Required for All Requests:
```
Authorization: Bearer <your-jwt-token>
Content-Type: application/json
```

## School Data Model

### School Entity Structure:
```json
{
  "schoolId": "UUID (auto-generated)",
  "schoolCode": "string (unique, max 20 chars)",
  "name": "string (required)",
  "address": "string (text)",
  "city": "string",
  "state": "string",
  "country": "string",
  "postalCode": "string (max 50 chars)",
  "contactEmail": "string",
  "contactPhone": "string (max 50 chars)",
  "logoUrl": "string",
  "websiteUrl": "string",
  "establishedYear": "integer (YEAR format)",
  "schoolType": "enum [PUBLIC, PRIVATE, INTERNATIONAL]",
  "registrationNumber": "string",
  "currentSubscriptionId": "string",
  "status": "enum [ACTIVE, SUSPENDED, TRIAL, INACTIVE]",
  "onboardingCompleted": "boolean (default: false)",
  "createdBy": "string",
  "createdAt": "datetime (auto-generated)",
  "updatedAt": "datetime (auto-updated)"
}
```

---

## API Endpoints

### 1. Create School

**Method:** `POST`  
**URL:** `http://localhost:8081/api/schools`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Request Body:**
```json
{
  "schoolCode": "SCH001",
  "name": "Springfield Elementary School",
  "address": "742 Evergreen Terrace, Springfield",
  "city": "Springfield",
  "state": "Illinois",
  "country": "USA",
  "postalCode": "62701",
  "contactEmail": "admin@springfield-elementary.edu",
  "contactPhone": "+1-555-0123",
  "logoUrl": "https://example.com/logo.png",
  "websiteUrl": "https://springfield-elementary.edu",
  "establishedYear": 1995,
  "schoolType": "PUBLIC",
  "registrationNumber": "REG123456",
  "status": "TRIAL",
  "createdBy": "admin@platform.com"
}
```

**Success Response (201 Created):**
```json
{
  "schoolId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "schoolCode": "SCH001",
  "name": "Springfield Elementary School",
  "address": "742 Evergreen Terrace, Springfield",
  "city": "Springfield",
  "state": "Illinois",
  "country": "USA",
  "postalCode": "62701",
  "contactEmail": "admin@springfield-elementary.edu",
  "contactPhone": "+1-555-0123",
  "logoUrl": "https://example.com/logo.png",
  "websiteUrl": "https://springfield-elementary.edu",
  "establishedYear": 1995,
  "schoolType": "PUBLIC",
  "registrationNumber": "REG123456",
  "currentSubscriptionId": null,
  "status": "TRIAL",
  "onboardingCompleted": false,
  "createdBy": "admin@platform.com",
  "createdAt": "2024-01-15T10:30:45",
  "updatedAt": "2024-01-15T10:30:45"
}
```

---

### 2. Get All Schools (Paginated)

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Query Parameters:**
- `page` (optional, default: 0) - Page number
- `size` (optional, default: 10) - Page size
- `sortBy` (optional, default: "createdAt") - Sort field
- `sortDir` (optional, default: "desc") - Sort direction (asc/desc)

**Example URL:**
```
http://localhost:8081/api/schools?page=0&size=5&sortBy=name&sortDir=asc
```

**Success Response (200 OK):**
```json
{
  "content": [
    {
      "schoolId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "schoolCode": "SCH001",
      "name": "Springfield Elementary School",
      "address": "742 Evergreen Terrace, Springfield",
      "city": "Springfield",
      "state": "Illinois",
      "country": "USA",
      "postalCode": "62701",
      "contactEmail": "admin@springfield-elementary.edu",
      "contactPhone": "+1-555-0123",
      "logoUrl": "https://example.com/logo.png",
      "websiteUrl": "https://springfield-elementary.edu",
      "establishedYear": 1995,
      "schoolType": "PUBLIC",
      "registrationNumber": "REG123456",
      "currentSubscriptionId": null,
      "status": "TRIAL",
      "onboardingCompleted": false,
      "createdBy": "admin@platform.com",
      "createdAt": "2024-01-15T10:30:45",
      "updatedAt": "2024-01-15T10:30:45"
    }
  ],
  "pageable": {
    "sort": {
      "sorted": true,
      "unsorted": false
    },
    "pageNumber": 0,
    "pageSize": 5,
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "numberOfElements": 1,
  "size": 5,
  "number": 0,
  "sort": {
    "sorted": true,
    "unsorted": false
  },
  "empty": false
}
```

---

### 3. Get All Schools (List)

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/all`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Success Response (200 OK):**
```json
[
  {
    "schoolId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "schoolCode": "SCH001",
    "name": "Springfield Elementary School",
    "city": "Springfield",
    "state": "Illinois",
    "status": "TRIAL",
    "schoolType": "PUBLIC",
    "createdAt": "2024-01-15T10:30:45"
  }
]
```

---

### 4. Get School by ID

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/{schoolId}`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URL:**
```
http://localhost:8081/api/schools/a1b2c3d4-e5f6-7890-abcd-ef1234567890
```

**Success Response (200 OK):**
```json
{
  "schoolId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "schoolCode": "SCH001",
  "name": "Springfield Elementary School",
  "address": "742 Evergreen Terrace, Springfield",
  "city": "Springfield",
  "state": "Illinois",
  "country": "USA",
  "postalCode": "62701",
  "contactEmail": "admin@springfield-elementary.edu",
  "contactPhone": "+1-555-0123",
  "logoUrl": "https://example.com/logo.png",
  "websiteUrl": "https://springfield-elementary.edu",
  "establishedYear": 1995,
  "schoolType": "PUBLIC",
  "registrationNumber": "REG123456",
  "currentSubscriptionId": null,
  "status": "TRIAL",
  "onboardingCompleted": false,
  "createdBy": "admin@platform.com",
  "createdAt": "2024-01-15T10:30:45",
  "updatedAt": "2024-01-15T10:30:45"
}
```

**Error Response (404 Not Found):**
```json
{
  "error": "School not found"
}
```

---

### 5. Get School by Code

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/code/{schoolCode}`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URL:**
```
http://localhost:8081/api/schools/code/SCH001
```

**Success Response (200 OK):** Same as Get School by ID

---

### 6. Update School

**Method:** `PUT`  
**URL:** `http://localhost:8081/api/schools/{schoolId}`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URL:**
```
http://localhost:8081/api/schools/a1b2c3d4-e5f6-7890-abcd-ef1234567890
```

**Request Body:**
```json
{
  "name": "Springfield Elementary School - Updated",
  "address": "742 Evergreen Terrace, Springfield, IL",
  "city": "Springfield",
  "state": "Illinois",
  "country": "USA",
  "postalCode": "62701-1234",
  "contactEmail": "updated-admin@springfield-elementary.edu",
  "contactPhone": "+1-555-0124",
  "logoUrl": "https://example.com/updated-logo.png",
  "websiteUrl": "https://new-springfield-elementary.edu",
  "establishedYear": 1995,
  "schoolType": "PUBLIC",
  "registrationNumber": "REG123456-UPD",
  "onboardingCompleted": true
}
```

**Success Response (200 OK):** Updated school object

---

### 7. Change School Status

**Method:** `PATCH`  
**URL:** `http://localhost:8081/api/schools/{schoolId}/status`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URL:**
```
http://localhost:8081/api/schools/a1b2c3d4-e5f6-7890-abcd-ef1234567890/status
```

**Request Body:**
```json
{
  "status": "ACTIVE"
}
```

**Valid Status Values:**
- `ACTIVE`
- `SUSPENDED`
- `TRIAL`
- `INACTIVE`

**Success Response (200 OK):** Updated school object with new status

---

### 8. Delete School

**Method:** `DELETE`  
**URL:** `http://localhost:8081/api/schools/{schoolId}`  
**Authorization:** SUPER_ADMIN only  

**Example URL:**
```
http://localhost:8081/api/schools/a1b2c3d4-e5f6-7890-abcd-ef1234567890
```

**Success Response (204 No Content):** Empty body

---

### 9. Get Schools by Status

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/status/{status}`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URLs:**
```
http://localhost:8081/api/schools/status/ACTIVE
http://localhost:8081/api/schools/status/TRIAL
http://localhost:8081/api/schools/status/SUSPENDED
http://localhost:8081/api/schools/status/INACTIVE
```

**Success Response (200 OK):** Array of schools with the specified status

---

### 10. Get Schools by Type

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/type/{schoolType}`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URLs:**
```
http://localhost:8081/api/schools/type/PUBLIC
http://localhost:8081/api/schools/type/PRIVATE
http://localhost:8081/api/schools/type/INTERNATIONAL
```

**Success Response (200 OK):** Array of schools with the specified type

---

### 11. Search Schools by Name

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/search`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Query Parameters:**
- `name` (required) - Search term for school name

**Example URL:**
```
http://localhost:8081/api/schools/search?name=Springfield
```

**Success Response (200 OK):** Array of schools matching the search term

---

### 12. Get Schools by City

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/city/{city}`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URL:**
```
http://localhost:8081/api/schools/city/Springfield
```

**Success Response (200 OK):** Array of schools in the specified city

---

### 13. Get Schools by State

**Method:** `GET`  
**URL:** `http://localhost:8081/api/schools/state/{state}`  
**Authorization:** SUPER_ADMIN or PLATFORM_ADMIN  

**Example URL:**
```
http://localhost:8081/api/schools/state/Illinois
```

**Success Response (200 OK):** Array of schools in the specified state

---

## Postman Collection Setup

### Environment Variables
Create these environment variables in Postman:
```
baseUrl: http://localhost:8081
jwtToken: <your-actual-jwt-token>
```

### Pre-request Script for Authentication
Add this to your collection or request pre-request script:
```javascript
pm.request.headers.add({
  key: 'Authorization',
  value: 'Bearer ' + pm.environment.get('jwtToken')
});
```

### Sample Test Scripts
Add to your request tests tab:
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has schoolId", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('schoolId');
});

pm.test("Response time is less than 1000ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(1000);
});
```

---

## Error Responses

### Common Error Codes:
- **400 Bad Request** - Invalid request data or parameters
- **401 Unauthorized** - Missing or invalid JWT token
- **403 Forbidden** - Insufficient permissions
- **404 Not Found** - Resource not found
- **500 Internal Server Error** - Server error

### Example Error Response:
```json
{
  "timestamp": "2024-01-15T10:30:45.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid school data provided",
  "path": "/api/schools"
}
```

---

## Notes for Postman Testing

1. **Authentication First**: Always obtain a JWT token from the auth endpoints before testing school APIs
2. **Environment Setup**: Use Postman environments to manage different server URLs (local, dev, staging)
3. **Data Dependencies**: Some endpoints require existing school data - create schools first before testing update/delete operations
4. **Role Requirements**: Ensure your JWT token has appropriate roles (SUPER_ADMIN or PLATFORM_ADMIN)
5. **UUID Format**: School IDs are UUIDs, ensure proper format when testing by ID
6. **Enum Values**: Use exact enum values (case-sensitive) for status and schoolType fields