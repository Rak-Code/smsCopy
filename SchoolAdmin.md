## School Admin Module - Testing Flow

This guide helps you test School Admin APIs end-to-end using JWT auth. Use Postman or PowerShell cURL.

### 1) Login to obtain a JWT

- Endpoint: `POST /api/auth/login`
- Purpose: Supports both Platform/Super Admin and School Admin login. Use a valid user.

Request JSON:
```json
{
  "username": "superadmin",
  "password": "<PASSWORD>"
}
```

PowerShell cURL:
```bash
curl -X POST "http://localhost:8080/api/auth/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"superadmin\",\"password\":\"<PASSWORD>\"}"
```

Successful Response:
```json
{
  "token": "<JWT>",
  "message": "Login successful",
  "role": "PLATFORM_ADMIN"
}
```

Copy the `token` and use it as `Authorization: Bearer <JWT>` for the following requests.

Note: Creating School Admins requires `SUPER_ADMIN` role (or Platform Admin where applicable).

### 2) Create School Admin

- Endpoint: `POST /api/school-admins`
- Auth: `Bearer <JWT>` of SUPER_ADMIN

Request JSON:
```json
{
  "schoolId": "<SCHOOL_ID>",
  "username": "principal_001",
  "email": "principal001@example.com",
  "password": "StrongPass@123",
  "firstName": "Alex",
  "lastName": "Morgan",
  "phoneNumber": "+1-555-0101",
  "department": "Administration"
}
```

PowerShell cURL:
```bash
curl -X POST "http://localhost:8080/api/school-admins" ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer <JWT>" ^
  -d "{\"schoolId\":\"<SCHOOL_ID>\",\"username\":\"principal_001\",\"email\":\"principal001@example.com\",\"password\":\"StrongPass@123\",\"firstName\":\"Alex\",\"lastName\":\"Morgan\",\"phoneNumber\":\"+1-555-0101\",\"department\":\"Administration\"}"
```

Expected Response:
```json
{ "success": true, "message": "School Admin created successfully! Username: principal_001", "data": null }
```

### 3) List School Admins of a School

- Endpoint: `GET /api/school-admins/school/{schoolId}`
- Auth: `Bearer <JWT>` of SUPER_ADMIN or PLATFORM_ADMIN

PowerShell cURL:
```bash
curl -X GET "http://localhost:8080/api/school-admins/school/<SCHOOL_ID>" ^
  -H "Authorization: Bearer <JWT>"
```

Expected Response (data is an array of admins):
```json
{ "success": true, "message": "School admins retrieved successfully", "data": [ { "userId": "...", "schoolId": "...", "schoolName": "...", "username": "principal_001", "email": "principal001@example.com", "status": "ACTIVE", "lastLogin": null, "createdAt": "...", "updatedAt": "..." } ] }
```

### 4) Get School Admin by Id

- Endpoint: `GET /api/school-admins/{userId}`
- Auth: `Bearer <JWT>` of SUPER_ADMIN or PLATFORM_ADMIN

```bash
curl -X GET "http://localhost:8080/api/school-admins/<USER_ID>" ^
  -H "Authorization: Bearer <JWT>"
```

### 5) Update School Admin (email/password, profile fields optional)

- Endpoint: `PUT /api/school-admins/{userId}`
- Auth: `Bearer <JWT>` of SUPER_ADMIN

Request JSON (any subset):
```json
{
  "email": "principal001_new@example.com",
  "password": "NewStrongPass@456",
  "firstName": "Alex",
  "lastName": "Morgan",
  "phoneNumber": "+1-555-2222",
  "department": "Admin"
}
```

```bash
curl -X PUT "http://localhost:8080/api/school-admins/<USER_ID>" ^
  -H "Content-Type: application/json" ^
  -H "Authorization: Bearer <JWT>" ^
  -d "{\"email\":\"principal001_new@example.com\",\"password\":\"NewStrongPass@456\"}"
```

Expected Response:
```json
{ "success": true, "message": "School Admin updated successfully!", "data": null }
```

### 6) Update School Admin Status

- Endpoint: `PUT /api/school-admins/{userId}/status?status=ACTIVE|INACTIVE|SUSPENDED`
- Auth: `Bearer <JWT>` of SUPER_ADMIN

```bash
curl -X PUT "http://localhost:8080/api/school-admins/<USER_ID>/status?status=INACTIVE" ^
  -H "Authorization: Bearer <JWT>"
```

### 7) Delete School Admin

- Endpoint: `DELETE /api/school-admins/{userId}`
- Auth: `Bearer <JWT>` of SUPER_ADMIN

```bash
curl -X DELETE "http://localhost:8080/api/school-admins/<USER_ID>" ^
  -H "Authorization: Bearer <JWT>"
```

Expected Response:
```json
{ "success": true, "message": "School Admin deleted successfully!", "data": null }
```

### 8) School Admin Login (optional direct endpoint)

- Endpoint: `POST /api/auth/school-admin/login`

Request JSON:
```json
{ "username": "principal_001", "password": "StrongPass@123" }
```

```bash
curl -X POST "http://localhost:8080/api/auth/school-admin/login" ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"principal_001\",\"password\":\"StrongPass@123\"}"
```

Response:
```json
{ "token": "<JWT>", "message": "School Admin login successful", "role": "SCHOOL_ADMIN" }
```

### Notes
- Set `Authorization: Bearer <JWT>` for all protected endpoints.
- `Create School Admin` requires a valid `schoolId` existing in `schools`.
- Username/email uniqueness is enforced; adjust per-school uniqueness if configured in DB.
- Swagger UI is available if enabled. Check `SWAGGER_SETUP_GUIDE.md`.


