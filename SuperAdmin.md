# SuperAdmin.md

This document describes how to test the Super Admin bootstrap flow using Postman. For now, the platform exposes only these public endpoints:
- POST /api/auth/register
- POST /api/auth/login

All other endpoints require a valid JWT token. The “Super Admin” is the only role involved at this stage.

## Base URL
- Local (example): http://localhost:8080
- Use a Postman environment variable:
    - key: baseUrl
    - value: http://localhost:8080

Then your requests become: {{baseUrl}}/api/auth/register, {{baseUrl}}/api/auth/login

## Entity Mapping (for reference)
Super Admins are persisted in the platform_admins table. Fields:
- admin_id: generated UUID (no need to send)
- username: unique
- email: unique
- password_hash: hashed automatically from password
- first_name, last_name: optional
- role: set as SUPER_ADMIN for bootstrap
- permissions: optional JSON string (defaults to null)
- status: defaults to active
- created_at, updated_at: auto-managed by DB/Hibernate
- last_login: updated on successful login

You only send the user-facing fields; server handles defaults and timestamps.

---

## 1) Super Admin Registration

- Method: POST
- URL: {{baseUrl}}/api/auth/register
- Headers:
    - Content-Type: application/json

Body (raw JSON):
```json
{
  "username": "superadmin",
  "email": "superadmin@example.com",
  "password": "StrongP@ssw0rd!",
  "firstName": "Sam",
  "lastName": "Admin"
}
```


Notes:
- Only the first Super Admin should typically be created via this public endpoint. Later, you may restrict further registrations or require an authenticated Super Admin to create more.
- Server will:
    - Hash password into password_hash
    - Set role to SUPER_ADMIN
    - Set status to active by default
    - Insert created_at/updated_at automatically

Possible success response (example):
```json
"Platform admin registered successfully"
```


Common error responses:
- 400 Bad Request (validation/uniqueness):
```json
"Username already exists"
```
```json
"Email already exists"
```

- 400 Bad Request (invalid payload):
```json
"Invalid registration data"
```


---

## 2) Super Admin Login

- Method: POST
- URL: {{baseUrl}}/api/auth/login
- Headers:
    - Content-Type: application/json

Body (raw JSON):
```json
{
  "username": "superadmin",
  "password": "StrongP@ssw0rd!"
}
```


Success response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "message": "Login successful"
}
```


Error response (bad credentials):
```json
{
  "token": null,
  "message": "Invalid username or password!"
}
```


Notes:
- On successful login, last_login is updated for the Super Admin.
- Keep the token for subsequent protected calls. In Postman, set it in an Environment variable, for example:
    - key: jwt
    - value: the token returned

---

## 3) Update Platform Admin Details

- Method: PUT
- URL: {{baseUrl}}/api/auth/admin/{username}
- Headers:
    - Content-Type: application/json
    - Authorization: Bearer {{jwt}}

Body (raw JSON) - all fields are optional:

## Suggested Postman Collection Structure

- Auth
    - Register Super Admin (POST {{baseUrl}}/api/auth/register)
    - Login (POST {{baseUrl}}/api/auth/login)
- Platform Admin Management (protected)
    - Update Platform Admin (PUT {{baseUrl}}/api/auth/admin/{username})
    - Delete Platform Admin (DELETE {{baseUrl}}/api/auth/admin/{username})
- Admin (protected — to be added later)
    - Create School (POST …) — future
    - Manage Plans (… ) — future

Environment variables:
- baseUrl = http://localhost:8080
- jwt = set from Login response

You can add a Postman Test script in the Login request to auto-save the token:
```
const json = pm.response.json();
if (json && json.token) {
  pm.environment.set("jwt", json.token);
}
```


---

## Validation and Defaults

- username: required, unique, non-empty
- email: required, unique, valid format
- password: required, non-empty; stored as a hash
- firstName/lastName: optional
- role: set to SUPER_ADMIN during registration (no need to send)
- status: defaults to active
- created_at/updated_at: set automatically
- permissions: optional; can be set later for fine-grained controls

Example with optional permissions (stringified JSON). This is not required, but supported if/when you add it:
```json
{
  "username": "owner",
  "email": "owner@example.com",
  "password": "Another@123",
  "firstName": "Org",
  "lastName": "Owner"
}
```

Server can later update permissions programmatically:
- permissions: {"canManagePlans": true, "canManageSchools": true}

---

## Troubleshooting

- 400 on register:
    - Duplicate username/email or invalid payload. Try a new username/email.
- 401 on protected routes:
    - Missing Authorization header or invalid/expired token.
- Make sure your app is running and baseUrl matches the actual server port.
- For local testing behind proxies, ensure CORS settings allow your origin if calling from a web client. Postman is not subject to CORS.

---

That’s it. You can now:
1) Register a Super Admin via /api/auth/register
2) Login via /api/auth/login
3) Update Platform Admin details via /api/auth/admin/{username} (PUT)
4) Delete Platform Admin via /api/auth/admin/{username} (DELETE)
5) Use the returned JWT in Authorization: Bearer … for all protected endpoints.

**Testing Flow:**
1. Register a Super Admin
2. Login to get JWT token
3. Save the token in Postman environment variable (jwt)
4. Test update endpoint with the token
5. Test delete endpoint with the token (be careful - this is permanent!)