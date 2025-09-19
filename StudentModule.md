# Student Module - Complete API Testing Guide

## 🎯 **Overview**

This comprehensive guide provides complete testing documentation for the Student Management Module with Postman-ready URLs, JSON payloads, and testing flows. The Student Module includes **25 endpoints** across Student Registration, Enrollment, Reports, RFID Management, and Statistics.

## 📋 **Table of Contents**

1. [Authentication Setup](#authentication-setup)
2. [Student Registration & Management](#student-registration--management)
3. [Student Enrollment Management](#student-enrollment-management)
4. [Student Listing & Search](#student-listing--search)
5. [Student Reports](#student-reports)
6. [RFID Card Management](#rfid-card-management)
7. [Statistics](#statistics)
8. [Validation](#validation)
9. [Complete Testing Flow](#complete-testing-flow)
10. [Postman Environment Setup](#postman-environment-setup)
11. [Error Handling](#error-handling)

---

## 🔐 **Authentication Setup**

### JWT Token Requirements
All endpoints require JWT authentication with Bearer token in the Authorization header.

**Header:**
```
Authorization: Bearer {jwt_token}
Content-Type: application/json
```

### Role-Based Access:
- **SCHOOL_ADMIN**: Full access to all endpoints
- **TEACHER**: Read access and attendance marking
- **STUDENT**: Self-access only

---

## 📚 **Student Registration & Management**

### 1. Register New Student

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/v1/students/register`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Register a new student with complete profile information

**Request Body:**
```json
{
  "schoolId": "{{schoolId}}",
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

**Success Response (201 Created):**
```json
{
  "studentId": "{{studentId}}",
  "schoolId": "{{schoolId}}",
  "userId": "user123456789",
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

### 2. Update Student Information

**Method:** `PUT`  
**URL:** `{{baseUrl}}/api/v1/students/{{studentId}}`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Update student profile information

**Request Body:**
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "middleName": "Michael",
  "dateOfBirth": "2010-05-15",
  "gender": "MALE",
  "bloodGroup": "A_POSITIVE",
  "nationality": "American",
  "religion": "Christian",
  "casteCategory": "GENERAL",
  "guardianName": "Robert Doe Sr.",
  "guardianRelation": "FATHER",
  "guardianOccupation": "Senior Software Engineer",
  "guardianPhone": "+1234567890",
  "guardianEmail": "robert.doe@example.com",
  "guardianAddressLine1": "456 Oak Avenue",
  "guardianAddressLine2": "Unit 5C",
  "guardianCity": "Springfield",
  "guardianState": "Illinois",
  "guardianPostalCode": "62701",
  "guardianCountry": "US",
  "emergencyContactName": "Mary Doe",
  "emergencyContactPhone": "+1234567891",
  "emergencyContactRelation": "Mother",
  "medicalConditions": "Asthma",
  "allergies": "Peanuts, Shellfish",
  "medications": "Inhaler as needed",
  "transportationMode": "PRIVATE",
  "busRouteId": null,
  "feeCategory": "REGULAR",
  "scholarshipPercentage": 15.0,
  "status": "ACTIVE",
  "profileImageUrl": "https://example.com/photos/john_doe_updated.jpg"
}
```

**Success Response (200 OK):** Updated student object

### 3. Get Student by ID

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/{{studentId}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER, or STUDENT (own profile)  
**Description:** Retrieve detailed student information

**Success Response (200 OK):** Complete student object

### 4. Get Student by Admission Number

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/admission/{{admissionNumber}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Find student by admission number

**Example URL:**
```
{{baseUrl}}/api/v1/students/admission/ADM2024001
```

### 5. Get Student by Student Code

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/code/{{studentCode}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Find student by student code

**Example URL:**
```
{{baseUrl}}/api/v1/students/code/S00001
```

### 6. Delete Student

**Method:** `DELETE`  
**URL:** `{{baseUrl}}/api/v1/students/{{studentId}}`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Delete a student record

**Success Response (204 No Content):** Empty body

---

## 🎓 **Student Enrollment Management**

### 7. Enroll Student in Class

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/v1/students/enroll`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Enroll a student in a specific class for an academic year

**Request Body:**
```json
{
  "studentId": "{{studentId}}",
  "classId": "{{classId}}",
  "academicYear": 2024,
  "enrollmentDate": "2024-01-15",
  "rollNumber": "001"
}
```

**Success Response (201 Created):**
```json
{
  "enrollmentId": "{{enrollmentId}}",
  "studentId": "{{studentId}}",
  "classId": "{{classId}}",
  "className": "Grade 6 - Section A",
  "sectionName": "A",
  "academicYear": 2024,
  "enrollmentDate": "2024-01-15",
  "rollNumber": "001",
  "status": "ENROLLED",
  "createdAt": "2024-01-15 10:35:00"
}
```

### 8. Update Student Enrollment

**Method:** `PUT`  
**URL:** `{{baseUrl}}/api/v1/students/enrollment/{{enrollmentId}}`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Update enrollment details

**Request Body:**
```json
{
  "studentId": "{{studentId}}",
  "classId": "{{classId}}",
  "academicYear": 2024,
  "enrollmentDate": "2024-01-15",
  "rollNumber": "002"
}
```

### 9. Get Student Enrollment History

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/{{studentId}}/enrollment-history`  
**Authorization:** SCHOOL_ADMIN, TEACHER, or STUDENT (own history)  
**Description:** Get complete enrollment history for a student

**Success Response (200 OK):**
```json
[
  {
    "enrollmentId": "{{enrollmentId}}",
    "studentId": "{{studentId}}",
    "classId": "{{classId}}",
    "className": "Grade 6 - Section A",
    "sectionName": "A",
    "academicYear": 2024,
    "enrollmentDate": "2024-01-15",
    "rollNumber": "001",
    "status": "ENROLLED",
    "createdAt": "2024-01-15 10:35:00"
  }
]
```

### 10. Get Current Enrollment

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/{{studentId}}/current-enrollment`  
**Authorization:** SCHOOL_ADMIN, TEACHER, or STUDENT (own enrollment)  
**Description:** Get current active enrollment for a student


### 11. Get Students with Filters

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get paginated list of students with comprehensive filtering

**Query Parameters:**
- `schoolId` (optional): School ID filter
- `classId` (optional): Class ID filter
- `sectionId` (optional): Section ID filter
- `academicYear` (optional): Academic year filter
- `gender` (optional): MALE, FEMALE, OTHER
- `status` (optional): ACTIVE, INACTIVE, GRADUATED, TRANSFERRED, DROPPED
- `religion` (optional): Religion filter
- `guardianCity` (optional): Guardian city/village filter
- `casteCategory` (optional): GENERAL, OBC, SC, ST, OTHER
- `feeCategory` (optional): Fee category filter
- `hasScholarship` (optional): true/false
- `transportationMode` (optional): SCHOOL_BUS, PRIVATE, WALKING, PUBLIC_TRANSPORT
- `page` (default: 0): Page number
- `size` (default: 20): Page size
- `sortBy` (default: firstName): Sort field
- `sortDirection` (default: ASC): ASC/DESC
- `searchTerm` (optional): Search in name, admission number, student code

**Example URLs:**
```
# Basic filtering
{{baseUrl}}/api/v1/students?gender=MALE&status=ACTIVE&page=0&size=20

# Advanced filtering with search
{{baseUrl}}/api/v1/students?classId={{classId}}&academicYear=2024&gender=FEMALE&hasScholarship=true&searchTerm=John&sortBy=lastName&sortDirection=DESC

# Village-wise filtering
{{baseUrl}}/api/v1/students?guardianCity=Springfield&casteCategory=GENERAL&transportationMode=SCHOOL_BUS
```

**Success Response (200 OK):**
```json
{
  "students": [
    {
      "studentId": "{{studentId}}",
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

### 12. Search Students

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/search`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Search students by name, admission number, or student code

**Query Parameters:**
- `searchTerm` (required): Search term
- `page` (default: 0): Page number
- `size` (default: 20): Page size

**Example URL:**
```
{{baseUrl}}/api/v1/students/search?searchTerm=John&page=0&size=10
```

### 13. Get Students by Class

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/class/{{classId}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get all students enrolled in a specific class

**Query Parameters:**
- `academicYear` (required): Academic year

**Example URL:**
```
{{baseUrl}}/api/v1/students/class/{{classId}}?academicYear=2024
```

**Success Response (200 OK):**
```json
[
  {
    "studentId": "{{studentId}}",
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
  }
]
```

### 14. Get Active Students

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/active`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get all active students in the school

---

## 📈 **Student Reports**

### 15. Generate Student Report

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/reports`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Generate comprehensive student report with filters

**Query Parameters:**
- `schoolId` (optional): School ID filter
- `classId` (optional): Class ID filter
- `sectionId` (optional): Section ID filter
- `academicYear` (optional): Academic year filter
- `gender` (optional): Gender filter
- `status` (optional): Status filter
- `religion` (optional): Religion filter
- `guardianCity` (optional): Village/City filter
- `casteCategory` (optional): Caste category filter
- `feeCategory` (optional): Fee category filter
- `hasScholarship` (optional): Scholarship filter
- `transportationMode` (optional): Transportation mode filter

**Example URL:**
```
{{baseUrl}}/api/v1/students/reports?classId={{classId}}&academicYear=2024&gender=MALE&hasScholarship=true
```

**Success Response (200 OK):**
```json
{
  "reportType": "STUDENT_COMPREHENSIVE_REPORT",
  "reportTitle": "Student Comprehensive Report - 2024",
  "generatedAt": "2024-01-15 16:00:00",
  "generatedBy": "School Admin",
  "filters": {
    "classId": "{{classId}}",
    "academicYear": 2024,
    "gender": "MALE",
    "hasScholarship": true
  },
  "students": [
    {
      "studentId": "{{studentId}}",
      "studentCode": "S00001",
      "admissionNumber": "ADM2024001",
      "fullName": "John Michael Doe",
      "gender": "MALE",
      "guardianName": "Robert Doe",
      "scholarshipPercentage": 10.0,
      "hasScholarship": true
    }
  ],
  "summary": {
    "totalStudents": 25,
    "maleStudents": 15,
    "femaleStudents": 10,
    "activeStudents": 25,
    "inactiveStudents": 0,
    "studentsWithScholarship": 5,
    "averageAge": 14.2,
    "studentsWithRfidCard": 12
  }
}
```

### 16. Get Students by Gender

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/reports/gender/{{gender}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get students filtered by gender

**Example URLs:**
```
{{baseUrl}}/api/v1/students/reports/gender/MALE
{{baseUrl}}/api/v1/students/reports/gender/FEMALE
{{baseUrl}}/api/v1/students/reports/gender/OTHER
```

### 17. Get Students by Religion

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/reports/religion/{{religion}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get students filtered by religion

**Example URL:**
```
{{baseUrl}}/api/v1/students/reports/religion/Christian
```

### 18. Get Students by Village/City

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/reports/village/{{village}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get students filtered by village/city

**Example URL:**
```
{{baseUrl}}/api/v1/students/reports/village/Springfield
```

### 19. Get Students with Scholarship

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/reports/scholarship`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get all students who have scholarships

### 20. Get Students by Status

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/reports/status/{{status}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get students filtered by status

**Example URLs:**
```
{{baseUrl}}/api/v1/students/reports/status/ACTIVE
{{baseUrl}}/api/v1/students/reports/status/INACTIVE
{{baseUrl}}/api/v1/students/reports/status/GRADUATED
{{baseUrl}}/api/v1/students/reports/status/TRANSFERRED
{{baseUrl}}/api/v1/students/reports/status/DROPPED
```

---

## 📷 **RFID Card Management**

### 21. Assign RFID Card

**Method:** `POST`  
**URL:** `{{baseUrl}}/api/v1/students/{{studentId}}/rfid-card`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Assign RFID card to a student for attendance automation

**Query Parameters:**
- `rfidCardNumber` (required): RFID card number

**Example URL:**
```
{{baseUrl}}/api/v1/students/{{studentId}}/rfid-card?rfidCardNumber=RFID123456789
```

**Success Response (200 OK):** Updated student object with RFID card information

### 22. Remove RFID Card

**Method:** `DELETE`  
**URL:** `{{baseUrl}}/api/v1/students/{{studentId}}/rfid-card`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Remove RFID card from a student

### 23. Get Student by RFID Card

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/rfid/{{rfidCardNumber}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Find student by RFID card number

**Example URL:**
```
{{baseUrl}}/api/v1/students/rfid/RFID123456789
```

### 24. Get Students Without RFID Cards

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/without-rfid`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get all students who don't have RFID cards assigned

**Success Response (200 OK):**
```json
[
  {
    "studentId": "{{studentId}}",
    "studentCode": "S00002",
    "admissionNumber": "ADM2024002",
    "fullName": "Jane Smith",
    "dateOfBirth": "2010-08-20",
    "age": 13,
    "gender": "FEMALE",
    "status": "ACTIVE",
    "guardianName": "Mark Smith",
    "guardianPhone": "+1234567892",
    "profileImageUrl": null,
    "hasRfidCard": false,
    "currentClassName": "Grade 6",
    "currentSectionName": "B",
    "rollNumber": "015",
    "currentAcademicYear": 2024
  }
]
```

---

## 📉 **Statistics**

### 25. Get Student Statistics

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/statistics`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get comprehensive student statistics for the school

**Success Response (200 OK):**
```json
{
  "totalStudents": 250,
  "maleStudents": 135,
  "femaleStudents": 115,
  "activeStudents": 240,
  "inactiveStudents": 10,
  "studentsWithScholarship": 45,
  "averageAge": 14.5,
  "studentsWithRfidCard": 180
}
```

### 26. Get Student Statistics by Academic Year

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/statistics/year/{{academicYear}}`  
**Authorization:** SCHOOL_ADMIN, TEACHER  
**Description:** Get student statistics for a specific academic year

**Example URL:**
```
{{baseUrl}}/api/v1/students/statistics/year/2024
```

---

## ✅ **Validation**

### 27. Check Admission Number Availability

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/validate/admission-number/{{admissionNumber}}`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Check if admission number is available

**Example URL:**
```
{{baseUrl}}/api/v1/students/validate/admission-number/ADM2024001
```

**Success Response (200 OK):**
```json
true
```

### 28. Check Student Code Availability

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/validate/student-code/{{studentCode}}`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Check if student code is available

**Example URL:**
```
{{baseUrl}}/api/v1/students/validate/student-code/S00001
```

### 29. Check RFID Card Availability

**Method:** `GET`  
**URL:** `{{baseUrl}}/api/v1/students/validate/rfid/{{rfidCardNumber}}`  
**Authorization:** SCHOOL_ADMIN  
**Description:** Check if RFID card number is available

**Example URL:**
```
{{baseUrl}}/api/v1/students/validate/rfid/RFID123456789
```

---

## 🔄 **Complete Testing Flow**

### **Phase 1: Setup and Authentication**
1. **Authenticate as SCHOOL_ADMIN**
   - Use login endpoint to get JWT token
   - Set token in Postman environment

### **Phase 2: Student Registration**
2. **Validate Admission Number** (Optional)
   ```
   GET /api/v1/students/validate/admission-number/ADM2024001
   ```

3. **Register New Student**
   ```
   POST /api/v1/students/register
   ```
   - Save `studentId` from response to environment

4. **Verify Student Registration**
   ```
   GET /api/v1/students/{{studentId}}
   ```

### **Phase 3: Student Enrollment**
5. **Enroll Student in Class**
   ```
   POST /api/v1/students/enroll
   ```
   - Save `enrollmentId` from response

6. **Verify Current Enrollment**
   ```
   GET /api/v1/students/{{studentId}}/current-enrollment
   ```

### **Phase 4: Student Management**
7. **Update Student Information**
   ```
   PUT /api/v1/students/{{studentId}}
   ```

8. **Assign RFID Card**
   ```
   POST /api/v1/students/{{studentId}}/rfid-card?rfidCardNumber=RFID123456789
   ```

### **Phase 5: Search and Filtering**
9. **Search Students**
   ```
   GET /api/v1/students/search?searchTerm=John
   ```

10. **Filter Students by Class**
    ```
    GET /api/v1/students/class/{{classId}}?academicYear=2024
    ```

11. **Advanced Filtering**
    ```
    GET /api/v1/students?gender=MALE&status=ACTIVE&hasScholarship=true
    ```

### **Phase 6: Reports and Statistics**
12. **Generate Student Report**
    ```
    GET /api/v1/students/reports?academicYear=2024
    ```

13. **Get Gender-wise Report**
    ```
    GET /api/v1/students/reports/gender/MALE
    ```

14. **Get Student Statistics**
    ```
    GET /api/v1/students/statistics
    ```

### **Phase 7: RFID Management**
15. **Find Student by RFID**
    ```
    GET /api/v1/students/rfid/RFID123456789
    ```

16. **Get Students Without RFID**
    ```
    GET /api/v1/students/without-rfid
    ```

### **Phase 8: Role-Based Testing**
17. **Test as TEACHER**
    - Login as TEACHER
    - Test read-only endpoints
    - Verify 403 errors on admin-only endpoints

18. **Test as STUDENT**
    - Login as STUDENT
    - Test self-access endpoints
    - Verify 403 errors on other students' data

---

## 🛠️ **Postman Environment Setup**

### **Environment Variables**
```json
{
  "baseUrl": "http://localhost:8080",
  "jwtToken": "your_jwt_token_here",
  "schoolId": "your_school_id",
  "studentId": "generated_student_id",
  "classId": "your_class_id",
  "enrollmentId": "generated_enrollment_id",
  "admissionNumber": "ADM2024001",
  "studentCode": "S00001",
  "rfidCardNumber": "RFID123456789"
}
```

### **Pre-request Script for Authentication**
```javascript
pm.request.headers.add({
    key: 'Authorization',
    value: 'Bearer ' + pm.environment.get('jwtToken')
});
```

### **Test Scripts for Data Extraction**
```javascript
// Extract student ID from registration response
if (pm.response.code === 201) {
    const responseJson = pm.response.json();
    pm.environment.set('studentId', responseJson.studentId);
    pm.environment.set('studentCode', responseJson.studentCode);
}

// Extract enrollment ID from enrollment response
if (pm.response.code === 201) {
    const responseJson = pm.response.json();
    pm.environment.set('enrollmentId', responseJson.enrollmentId);
}

// Validate successful response
pm.test('Status code is 200 or 201', function () {
    pm.expect(pm.response.code).to.be.oneOf([200, 201]);
});

pm.test('Response has required fields', function () {
    const responseJson = pm.response.json();
    pm.expect(responseJson).to.have.property('studentId');
});
```

---

## ⚠️ **Error Handling**

### **Common Error Responses**

#### **400 Bad Request**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "errors": [
    {
      "field": "email",
      "message": "Please provide a valid email address"
    },
    {
      "field": "guardianPhone",
      "message": "Please provide a valid phone number"
    }
  ]
}
```

#### **403 Forbidden**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied - SCHOOL_ADMIN role required"
}
```

#### **404 Not Found**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with ID: student123"
}
```

#### **409 Conflict**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Student with admission number ADM2024001 already exists"
}
```

### **Status Code Reference**
- **200 OK**: Successful GET, PUT requests
- **201 Created**: Successful POST requests (creation)
- **204 No Content**: Successful DELETE requests
- **400 Bad Request**: Validation errors, invalid data
- **401 Unauthorized**: Missing or invalid JWT token
- **403 Forbidden**: Insufficient permissions
- **404 Not Found**: Resource not found
- **409 Conflict**: Duplicate data conflicts
- **500 Internal Server Error**: Server-side errors

---

## 📝 **Enum Values Reference**

### **Gender**
- `MALE`
- `FEMALE`
- `OTHER`

### **Blood Group**
- `A_POSITIVE` (A+)
- `A_NEGATIVE` (A-)
- `B_POSITIVE` (B+)
- `B_NEGATIVE` (B-)
- `AB_POSITIVE` (AB+)
- `AB_NEGATIVE` (AB-)
- `O_POSITIVE` (O+)
- `O_NEGATIVE` (O-)

### **Caste Category**
- `GENERAL`
- `OBC`
- `SC`
- `ST`
- `OTHER`

### **Guardian Relation**
- `FATHER`
- `MOTHER`
- `GRANDFATHER`
- `GRANDMOTHER`
- `UNCLE`
- `AUNT`
- `GUARDIAN`

### **Transportation Mode**
- `SCHOOL_BUS`
- `PRIVATE`
- `WALKING`
- `PUBLIC_TRANSPORT`

### **Student Status**
- `ACTIVE`
- `INACTIVE`
- `GRADUATED`
- `TRANSFERRED`
- `DROPPED`

---

## 📊 **Performance Testing Tips**

### **Load Testing Scenarios**
1. **Bulk Registration**: Test multiple student registrations
2. **Concurrent Searches**: Test multiple search queries simultaneously
3. **Large Dataset Filtering**: Test with 1000+ students
4. **Report Generation**: Test with various filter combinations

### **Optimization Recommendations**
1. Use pagination for large datasets
2. Limit search result size
3. Cache frequently accessed data
4. Use database indexes for search fields

---

## 🎆 **Conclusion**

This comprehensive Student Module testing guide provides:

- ✅ **29 Complete API Endpoints** with full documentation
- ✅ **Postman-Ready URLs** with environment variables
- ✅ **Complete JSON Payloads** for all requests
- ✅ **Role-Based Testing Scenarios** for security validation
- ✅ **Complete Testing Flow** from registration to reports
- ✅ **Error Handling** with all possible error scenarios
- ✅ **Performance Testing Guidelines** for production readiness

### **Ready for Integration**
The Student Module is fully implemented and tested, providing:
- Complete student lifecycle management
- Advanced filtering and search capabilities
- Comprehensive reporting system
- RFID integration for automation
- Role-based security implementation
- Multi-tenant architecture support

**🚀 The Student Management Module is production-ready!**