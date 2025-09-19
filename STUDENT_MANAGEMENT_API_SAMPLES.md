# Student Management Module - API Sample Payloads

This document contains sample request and response payloads for testing the Student Management Module APIs.

## 1. Student Registration API

### Request: `POST /api/v1/students/register`

```json
{
  "schoolId": "SCH001",
  "username": "john.doe2024",
  "email": "john.doe@example.com",
  "password": "SecurePass123",
  "firstName": "John",
  "lastName": "Doe",
  "middleName": "Michael",
  "dateOfBirth": "2010-05-15",
  "gender": "MALE",
  "bloodGroup": "A_POSITIVE",
  "nationality": "American",
  "religion": "Christian",
  "casteCategory": "GENERAL",
  "admissionNumber": "ADM2024001",
  "admissionDate": "2024-01-15",
  "academicYearAdmitted": 2024,
  "previousSchoolName": "ABC Elementary School",
  "previousClass": "Grade 5",
  "transferCertificateNumber": "TC2023456",
  "guardianName": "Robert Doe",
  "guardianRelation": "FATHER",
  "guardianOccupation": "Software Engineer",
  "guardianPhone": "+1234567890",
  "guardianEmail": "robert.doe@example.com",
  "guardianAddressLine1": "123 Main Street",
  "guardianAddressLine2": "Apt 4B",
  "guardianCity": "Springfield",
  "guardianState": "Illinois",
  "guardianPostalCode": "62701",
  "guardianCountry": "US",
  "emergencyContactName": "Mary Doe",
  "emergencyContactPhone": "+1234567891",
  "emergencyContactRelation": "Mother",
  "medicalConditions": "None",
  "allergies": "Peanuts",
  "medications": "None",
  "transportationMode": "SCHOOL_BUS",
  "busRouteId": "ROUTE001",
  "feeCategory": "REGULAR",
  "scholarshipPercentage": 10.0,
  "profileImageUrl": "https://example.com/photos/john_doe.jpg"
}
```

### Response: `200 OK`

```json
{
  "studentId": "STU0001",
  "schoolId": "SCH001",
  "userId": "USR0001",
  "studentCode": "S00001",
  "admissionNumber": "ADM2024001",
  "firstName": "John",
  "lastName": "Doe",
  "middleName": "Michael",
  "fullName": "John Michael Doe",
  "dateOfBirth": "2010-05-15",
  "age": 14,
  "gender": "MALE",
  "bloodGroup": "A_POSITIVE",
  "nationality": "American",
  "religion": "Christian",
  "casteCategory": "GENERAL",
  "previousSchoolName": "ABC Elementary School",
  "previousClass": "Grade 5",
  "transferCertificateNumber": "TC2023456",
  "admissionDate": "2024-01-15",
  "academicYearAdmitted": 2024,
  "guardianName": "Robert Doe",
  "guardianRelation": "FATHER",
  "guardianOccupation": "Software Engineer",
  "guardianPhone": "+1234567890",
  "guardianEmail": "robert.doe@example.com",
  "guardianAddressLine1": "123 Main Street",
  "guardianAddressLine2": "Apt 4B",
  "guardianCity": "Springfield",
  "guardianState": "Illinois",
  "guardianPostalCode": "62701",
  "guardianCountry": "US",
  "emergencyContactName": "Mary Doe",
  "emergencyContactPhone": "+1234567891",
  "emergencyContactRelation": "Mother",
  "medicalConditions": "None",
  "allergies": "Peanuts",
  "medications": "None",
  "transportationMode": "SCHOOL_BUS",
  "busRouteId": "ROUTE001",
  "feeCategory": "REGULAR",
  "scholarshipPercentage": 10.0,
  "hasScholarship": true,
  "status": "ACTIVE",
  "profileImageUrl": "https://example.com/photos/john_doe.jpg",
  "rfidCardNumber": null,
  "hasRfidCard": false,
  "rfidCardAssignedAt": null,
  "createdAt": "2024-01-15 10:30:00",
  "updatedAt": "2024-01-15 10:30:00",
  "currentEnrollment": null
}
```

## 2. Student Enrollment API

### Request: `POST /api/v1/students/enroll`

```json
{
  "studentId": "STU0001",
  "classId": "CLS001",
  "academicYear": 2024,
  "enrollmentDate": "2024-01-15",
  "rollNumber": "001"
}
```

### Response: `200 OK`

```json
{
  "enrollmentId": "ENR0001",
  "studentId": "STU0001",
  "classId": "CLS001",
  "className": "Grade 6 - Section A",
  "sectionName": "A",
  "academicYear": 2024,
  "enrollmentDate": "2024-01-15",
  "rollNumber": "001",
  "status": "ENROLLED",
  "createdAt": "2024-01-15 10:35:00"
}
```

## 3. Student List with Filters API

### Request: `GET /api/v1/students?schoolId=SCH001&gender=MALE&status=ACTIVE&page=0&size=20`

### Response: `200 OK`

```json
{
  "students": [
    {
      "studentId": "STU0001",
      "studentCode": "S00001",
      "admissionNumber": "ADM2024001",
      "fullName": "John Michael Doe",
      "dateOfBirth": "2010-05-15",
      "age": 14,
      "gender": "MALE",
      "status": "ACTIVE",
      "guardianName": "Robert Doe",
      "guardianPhone": "+1234567890",
      "profileImageUrl": "https://example.com/photos/john_doe.jpg",
      "hasRfidCard": false,
      "currentClassName": "Grade 6",
      "currentSectionName": "A",
      "rollNumber": "001",
      "currentAcademicYear": 2024
    },
    {
      "studentId": "STU0002",
      "studentCode": "S00002",
      "admissionNumber": "ADM2024002",
      "fullName": "Michael Johnson",
      "dateOfBirth": "2009-08-22",
      "age": 14,
      "gender": "MALE",
      "status": "ACTIVE",
      "guardianName": "David Johnson",
      "guardianPhone": "+1234567892",
      "profileImageUrl": "https://example.com/photos/michael_johnson.jpg",
      "hasRfidCard": true,
      "currentClassName": "Grade 7",
      "currentSectionName": "B",
      "rollNumber": "005",
      "currentAcademicYear": 2024
    }
  ],
  "totalElements": 45,
  "totalPages": 3,
  "currentPage": 0,
  "pageSize": 20,
  "hasNext": true,
  "hasPrevious": false
}
```

## 4. Attendance Marking API

### Request: `POST /api/v1/attendance/mark`

```json
{
  "studentId": "STU0001",
  "classId": "CLS001",
  "attendanceDate": "2024-01-15",
  "status": "PRESENT",
  "notes": "On time"
}
```

### Response: `200 OK`

```json
{
  "attendanceId": "ATT000001",
  "schoolId": "SCH001",
  "studentId": "STU0001",
  "classId": "CLS001",
  "attendanceDate": "2024-01-15",
  "status": "PRESENT",
  "markedBy": "STF001",
  "markedByName": "Mrs. Smith",
  "markedAt": "2024-01-15 09:15:00",
  "notes": "On time",
  "createdAt": "2024-01-15 09:15:00",
  "updatedAt": "2024-01-15 09:15:00",
  "studentName": "John Michael Doe",
  "studentCode": "S00001",
  "rollNumber": "001",
  "className": "Grade 6",
  "sectionName": "A"
}
```

## 5. Bulk Attendance Marking API

### Request: `POST /api/v1/attendance/bulk-mark`

```json
{
  "classId": "CLS001",
  "attendanceDate": "2024-01-15",
  "studentAttendances": [
    {
      "studentId": "STU0001",
      "status": "PRESENT",
      "notes": "On time"
    },
    {
      "studentId": "STU0002",
      "status": "ABSENT",
      "notes": "Sick leave"
    },
    {
      "studentId": "STU0003",
      "status": "LATE",
      "notes": "Arrived 10 minutes late"
    }
  ]
}
```

### Response: `200 OK`

```json
{
  "classId": "CLS001",
  "className": "Grade 6 - Section A",
  "attendanceDate": "2024-01-15",
  "totalStudents": 3,
  "successfullyMarked": 3,
  "failed": 0,
  "errors": [],
  "markedAttendances": [
    {
      "attendanceId": "ATT000001",
      "studentId": "STU0001",
      "status": "PRESENT",
      "studentName": "John Michael Doe",
      "rollNumber": "001"
    },
    {
      "attendanceId": "ATT000002",
      "studentId": "STU0002",
      "status": "ABSENT",
      "studentName": "Sarah Wilson",
      "rollNumber": "002"
    },
    {
      "attendanceId": "ATT000003",
      "studentId": "STU0003",
      "status": "LATE",
      "studentName": "Mike Brown",
      "rollNumber": "003"
    }
  ],
  "processedAt": "2024-01-15 09:20:00"
}
```

## 6. Attendance Report API

### Request: `GET /api/v1/attendance/report?schoolId=SCH001&classId=CLS001&startDate=2024-01-01&endDate=2024-01-31&reportType=MONTHLY`

### Response: `200 OK`

```json
{
  "reportType": "MONTHLY",
  "reportTitle": "Monthly Attendance Report - January 2024",
  "generatedAt": "2024-01-31 16:00:00",
  "generatedBy": "Mrs. Smith",
  "filters": {
    "schoolId": "SCH001",
    "classId": "CLS001",
    "startDate": "2024-01-01",
    "endDate": "2024-01-31",
    "reportType": "MONTHLY"
  },
  "startDate": "2024-01-01",
  "endDate": "2024-01-31",
  "attendances": [
    // ... attendance records
  ],
  "summary": {
    "totalDays": 22,
    "totalStudents": 25,
    "totalPresentDays": 480,
    "totalAbsentDays": 60,
    "totalLateDays": 10,
    "totalHalfDays": 0,
    "totalExcusedDays": 0,
    "overallAttendancePercentage": 87.27,
    "averageAttendancePercentage": 87.27,
    "dailyBreakdown": {
      "2024-01-01": {
        "date": "2024-01-01",
        "totalStudents": 25,
        "presentCount": 23,
        "absentCount": 2,
        "lateCount": 0,
        "halfDayCount": 0,
        "excusedCount": 0,
        "attendancePercentage": 92.0
      }
      // ... more daily summaries
    },
    "studentBreakdown": [
      {
        "studentId": "STU0001",
        "studentName": "John Michael Doe",
        "studentCode": "S00001",
        "rollNumber": "001",
        "totalDays": 22,
        "presentDays": 20,
        "absentDays": 2,
        "lateDays": 0,
        "halfDays": 0,
        "excusedDays": 0,
        "attendancePercentage": 90.91,
        "attendanceGrade": "Excellent",
        "recentAttendance": [
          {
            "date": "2024-01-31",
            "status": "PRESENT",
            "notes": null
          }
          // ... more recent attendance
        ]
      }
      // ... more student summaries
    ]
  }
}
```

## 7. ID Card Generation API

### Request: `POST /api/v1/students/id-cards/generate`

```json
{
  "studentId": "STU0001",
  "issueDate": "2024-01-15",
  "expiryDate": "2025-01-15",
  "cardTemplateUrl": "https://example.com/templates/default.png",
  "notes": "First ID card issued",
  "includeQrCode": true,
  "includeBarcode": true,
  "includePhoto": true,
  "cardTheme": "BLUE"
}
```

### Response: `200 OK`

```json
{
  "cardId": "SIC0001",
  "schoolId": "SCH001",
  "studentId": "STU0001",
  "cardNumber": "IDC2024001",
  "issueDate": "2024-01-15",
  "expiryDate": "2025-01-15",
  "status": "ACTIVE",
  "qrCode": "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAQAAAAEA...",
  "barcode": "IDC2024001",
  "cardTemplateUrl": "https://example.com/templates/default.png",
  "generatedCardUrl": "https://example.com/generated-cards/SIC0001.pdf",
  "generatedBy": "ADM001",
  "generatedByName": "School Admin",
  "generatedAt": "2024-01-15 11:00:00",
  "notes": "First ID card issued",
  "createdAt": "2024-01-15 11:00:00",
  "updatedAt": "2024-01-15 11:00:00",
  "student": {
    "studentId": "STU0001",
    "studentCode": "S00001",
    "admissionNumber": "ADM2024001",
    "firstName": "John",
    "lastName": "Doe",
    "fullName": "John Michael Doe",
    "dateOfBirth": "2010-05-15",
    "gender": "MALE",
    "bloodGroup": "A+",
    "className": "Grade 6",
    "sectionName": "A",
    "rollNumber": "001",
    "profileImageUrl": "https://example.com/photos/john_doe.jpg",
    "guardianName": "Robert Doe",
    "guardianPhone": "+1234567890"
  },
  "school": {
    "schoolId": "SCH001",
    "schoolCode": "SC0001",
    "schoolName": "Springfield Elementary School",
    "schoolAddress": "456 School Street, Springfield, IL 62701",
    "schoolPhone": "+1234567800",
    "schoolEmail": "info@springfield-elementary.edu",
    "schoolLogoUrl": "https://example.com/logos/school_logo.png"
  },
  "isActive": true,
  "isExpired": false,
  "isValid": true,
  "daysUntilExpiry": 365
}
```

## 8. Student Statistics API

### Request: `GET /api/v1/students/statistics?schoolId=SCH001`

### Response: `200 OK`

```json
{
  "totalStudents": 450,
  "maleStudents": 235,
  "femaleStudents": 215,
  "activeStudents": 445,
  "inactiveStudents": 5,
  "studentsWithScholarship": 45,
  "averageAge": 12.5,
  "studentsWithRfidCard": 380
}
```

## 9. Error Responses

### Validation Error: `400 Bad Request`

```json
{
  "timestamp": "2024-01-15T10:30:00.000Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/students/register",
  "details": [
    {
      "field": "firstName",
      "message": "First name is required"
    },
    {
      "field": "email",
      "message": "Please provide a valid email address"
    }
  ]
}
```

### Not Found Error: `404 Not Found`

```json
{
  "timestamp": "2024-01-15T10:30:00.000Z",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with ID: STU9999",
  "path": "/api/v1/students/STU9999"
}
```

### Unauthorized Error: `401 Unauthorized`

```json
{
  "timestamp": "2024-01-15T10:30:00.000Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "Access token is missing or invalid",
  "path": "/api/v1/students/register"
}
```

### Forbidden Error: `403 Forbidden`

```json
{
  "timestamp": "2024-01-15T10:30:00.000Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Insufficient privileges. Only SCHOOL_ADMIN can register students",
  "path": "/api/v1/students/register"
}
```

## 10. API Testing Notes

### Authentication Headers
All requests should include:
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

### School Context
Most APIs require `schoolId` parameter to ensure multi-tenant data isolation.

### Role-Based Access:
- **SCHOOL_ADMIN**: Full access to all student management operations
- **TEACHER**: Can view students, mark attendance, view reports
- **STUDENT**: Can only view own profile and attendance

### Testing Sequence:
1. Register a student
2. Enroll student in a class
3. Mark attendance
4. Generate ID card
5. Generate reports
6. Test error scenarios

### Mock Data for Testing:
- Use school_id: "SCH001" for all tests
- Use class_id: "CLS001" for Grade 6 Section A
- Use academic year: 2024 for current year
- Teacher ID for marking attendance: "STF001"
