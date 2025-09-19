# School Creation API Guide

## Endpoint
```
POST /api/schools/create
```

## Authentication
- Requires JWT token with `SUPER_ADMIN` or `PLATFORM_ADMIN` role
- Include token in Authorization header: `Bearer <your-jwt-token>`

## Required Fields
The following fields are **mandatory** for school creation:

```json
{
  "schoolCode": "SCH001",           // Required: Unique school code (max 20 chars)
  "name": "Example School",         // Required: School name (max 255 chars)
  "schoolType": "PUBLIC",           // Required: One of PUBLIC, PRIVATE, INTERNATIONAL, CHARTER
  "country": "US"                   // Required: Country code (max 2 chars, defaults to "US")
}
```

## Optional Fields
```json
{
  "shortName": "Example",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "postalCode": "10001",
  "contactEmail": "contact@example.edu",
  "contactPhone": "+1-555-0123",
  "logoUrl": "https://example.com/logo.png",
  "websiteUrl": "https://example.edu",
  "establishedYear": 1990,
  "registrationNumber": "REG123456",
  "taxId": "TAX123456789"
}
```

## Example Request
```bash
curl -X POST http://localhost:8081/api/schools/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "schoolCode": "SCH001",
    "name": "Example High School",
    "schoolType": "PUBLIC",
    "country": "US",
    "address": "123 Education St",
    "city": "New York",
    "state": "NY",
    "contactEmail": "info@example.edu"
  }'
```

## Success Response (201 Created)
```json
{
  "schoolId": "abc123def456...",
  "schoolCode": "SCH001",
  "name": "Example High School",
  "schoolType": "PUBLIC",
  "country": "US",
  "status": "ACTIVE",
  "onboardingCompleted": false,
  "createdAt": "2025-01-16T10:55:50",
  "updatedAt": "2025-01-16T10:55:50"
}
```

## Error Responses (400 Bad Request)

### Missing Required Fields
```json
{
  "error": "School code is required and cannot be empty"
}
```

```json
{
  "error": "School name is required and cannot be empty"
}
```

```json
{
  "error": "School type is required. Valid values: PUBLIC, PRIVATE, INTERNATIONAL, CHARTER"
}
```

### Duplicate Values
```json
{
  "error": "School code already exists: SCH001"
}
```

```json
{
  "error": "Registration number already exists: REG123456"
}
```

### Validation Errors
```json
{
  "error": "School code must not exceed 20 characters"
}
```

## Common Issues and Solutions

1. **400 Bad Request with no error message**: This was fixed - now returns specific error messages
2. **Missing required fields**: Ensure all required fields are provided
3. **Invalid school type**: Use only: PUBLIC, PRIVATE, INTERNATIONAL, CHARTER
4. **Duplicate school code**: Each school must have a unique school code
5. **Authentication issues**: Ensure valid JWT token with proper role

## School Types
- `PUBLIC`: Public/government schools
- `PRIVATE`: Private schools
- `INTERNATIONAL`: International schools
- `CHARTER`: Charter schools

## Status Values
- `ACTIVE`: School is active (default)
- `INACTIVE`: School is inactive
- `SUSPENDED`: School is suspended





