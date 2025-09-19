# Calendar Management Module - API Documentation

## Overview
The Calendar Management Module provides comprehensive functionality for managing school calendar events including holidays, events, and meetings. It supports role-based access control where school admins can create/modify events and all authenticated users can view relevant events.

## Authentication
All endpoints require JWT authentication. Include the JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## Base URL
```
/api/calendar
```

## Endpoints

### 1. Create Calendar Event (School Admin Only)
**POST** `/api/calendar/events`

Creates a new calendar event (holiday, event, or meeting).

#### Request Body
```json
{
  "title": "Annual Sports Day",
  "description": "School's annual sports day with various competitions",
  "eventType": "EVENT",
  "startDate": "2024-03-15",
  "endDate": "2024-03-15",
  "startTime": "09:00:00",
  "endTime": "17:00:00",
  "isAllDay": false,
  "audienceType": "SCHOOL_WIDE",
  "location": "School Ground",
  "organizerName": "Sports Committee",
  "organizerContact": "sports@school.com",
  "reminderMinutes": 30,
  "sessionId": "session123"
}
```

#### Response
```json
{
  "success": true,
  "message": "Calendar event created successfully",
  "data": {
    "eventId": "event123456789",
    "schoolId": "school123",
    "sessionId": "session123",
    "title": "Annual Sports Day",
    "description": "School's annual sports day with various competitions",
    "eventType": "EVENT",
    "startDate": "2024-03-15",
    "endDate": "2024-03-15",
    "startTime": "09:00:00",
    "endTime": "17:00:00",
    "isAllDay": false,
    "audienceType": "SCHOOL_WIDE",
    "location": "School Ground",
    "organizerName": "Sports Committee",
    "organizerContact": "sports@school.com",
    "reminderMinutes": 30,
    "status": "ACTIVE",
    "createdBy": "user123",
    "createdAt": "2024-01-15 10:30:00",
    "updatedAt": "2024-01-15 10:30:00",
    "isMultiDay": false,
    "isTimeSpecific": true,
    "isRecurring": false
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 2. Get All Calendar Events (Filtered)
**GET** `/api/calendar/events`

Retrieves calendar events with optional filtering and pagination.

#### Query Parameters
- `sessionId` (optional): Filter by academic session
- `eventType` (optional): Filter by event type (HOLIDAY, EVENT, MEETING)
- `audienceType` (optional): Filter by audience type (SCHOOL_WIDE, CLASS_SPECIFIC, TEACHER_SPECIFIC, STUDENT_SPECIFIC)
- `targetClassId` (optional): Filter by target class ID
- `targetTeacherId` (optional): Filter by target teacher ID
- `targetStudentId` (optional): Filter by target student ID
- `startDateFrom` (optional): Filter events starting from this date
- `startDateTo` (optional): Filter events starting until this date
- `endDateFrom` (optional): Filter events ending from this date
- `endDateTo` (optional): Filter events ending until this date
- `status` (optional): Filter by status (ACTIVE, CANCELLED, COMPLETED)
- `searchTerm` (optional): Search in title and description
- `page` (default: 0): Page number for pagination
- `size` (default: 20): Number of items per page
- `sortBy` (default: startDate): Field to sort by
- `sortDirection` (default: ASC): Sort direction (ASC, DESC)

#### Example Request
```
GET /api/calendar/events?eventType=HOLIDAY&startDateFrom=2024-01-01&startDateTo=2024-12-31&page=0&size=10
```

#### Response
```json
{
  "success": true,
  "message": "Calendar events retrieved successfully",
  "data": {
    "events": [
      {
        "eventId": "event123456789",
        "schoolId": "school123",
        "title": "New Year Holiday",
        "eventType": "HOLIDAY",
        "startDate": "2024-01-01",
        "endDate": "2024-01-01",
        "isAllDay": true,
        "audienceType": "SCHOOL_WIDE",
        "status": "ACTIVE"
      }
    ],
    "totalElements": 1,
    "totalPages": 1,
    "currentPage": 0,
    "pageSize": 10,
    "hasNext": false,
    "hasPrevious": false
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 3. Get Calendar Event by ID
**GET** `/api/calendar/events/{eventId}`

Retrieves a specific calendar event by its ID.

#### Response
```json
{
  "success": true,
  "message": "Calendar event retrieved successfully",
  "data": {
    "eventId": "event123456789",
    "schoolId": "school123",
    "title": "Annual Sports Day",
    "description": "School's annual sports day with various competitions",
    "eventType": "EVENT",
    "startDate": "2024-03-15",
    "endDate": "2024-03-15",
    "startTime": "09:00:00",
    "endTime": "17:00:00",
    "isAllDay": false,
    "audienceType": "SCHOOL_WIDE",
    "location": "School Ground",
    "organizerName": "Sports Committee",
    "organizerContact": "sports@school.com",
    "reminderMinutes": 30,
    "status": "ACTIVE",
    "createdBy": "user123",
    "createdAt": "2024-01-15 10:30:00",
    "updatedAt": "2024-01-15 10:30:00",
    "isMultiDay": false,
    "isTimeSpecific": true,
    "isRecurring": false
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 4. Update Calendar Event (School Admin Only)
**PUT** `/api/calendar/events/{eventId}`

Updates an existing calendar event.

#### Request Body
```json
{
  "title": "Updated Annual Sports Day",
  "description": "Updated description for sports day",
  "eventType": "EVENT",
  "startDate": "2024-03-16",
  "endDate": "2024-03-16",
  "startTime": "10:00:00",
  "endTime": "18:00:00",
  "isAllDay": false,
  "audienceType": "SCHOOL_WIDE",
  "location": "Updated School Ground",
  "organizerName": "Updated Sports Committee",
  "organizerContact": "updated-sports@school.com",
  "reminderMinutes": 60,
  "status": "ACTIVE"
}
```

### 5. Delete Calendar Event (School Admin Only)
**DELETE** `/api/calendar/events/{eventId}`

Deletes a calendar event.

#### Response
```json
{
  "success": true,
  "message": "Calendar event deleted successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

### 6. Cancel Calendar Event (School Admin Only)
**PATCH** `/api/calendar/events/{eventId}/cancel?reason=Weather conditions`

Cancels a calendar event with optional reason.

### 7. Complete Calendar Event (School Admin Only)
**PATCH** `/api/calendar/events/{eventId}/complete`

Marks a calendar event as completed.

### 8. Get Events by Type
**GET** `/api/calendar/events/type/{eventType}`

Retrieves events by type (HOLIDAY, EVENT, MEETING).

### 9. Get Events by Audience Type
**GET** `/api/calendar/events/audience/{audienceType}`

Retrieves events by audience type (SCHOOL_WIDE, CLASS_SPECIFIC, TEACHER_SPECIFIC, STUDENT_SPECIFIC).

### 10. Get Class-Specific Events
**GET** `/api/calendar/events/class/{classId}`

Retrieves events specific to a class.

### 11. Get Teacher-Specific Events
**GET** `/api/calendar/events/teacher/{teacherId}`

Retrieves events specific to a teacher.

### 12. Get Student-Specific Events
**GET** `/api/calendar/events/student/{studentId}`

Retrieves events specific to a student.

### 13. Get Events by Date Range
**GET** `/api/calendar/events/date-range?startDate=2024-01-01&endDate=2024-12-31`

Retrieves events within a specific date range.

### 14. Get Upcoming Events
**GET** `/api/calendar/events/upcoming?days=7`

Retrieves upcoming events for the next N days (default: 7 days).

### 15. Get Overdue Events
**GET** `/api/calendar/events/overdue`

Retrieves overdue events (past events that are not completed).

### 16. Search Events
**GET** `/api/calendar/events/search?searchTerm=sports`

Searches events by title or description.

### 17. Get Events for Specific Date
**GET** `/api/calendar/events/date/2024-03-15`

Retrieves events for a specific date.

### 18. Get Events for Current Month
**GET** `/api/calendar/events/current-month`

Retrieves events for the current month.

### 19. Get Events for Current Session
**GET** `/api/calendar/events/current-session`

Retrieves events for the current academic session.

### 20. Get Calendar Statistics
**GET** `/api/calendar/stats?sessionId=session123`

Retrieves calendar statistics and summary.

#### Response
```json
{
  "success": true,
  "message": "Calendar statistics retrieved successfully",
  "data": {
    "schoolId": "school123",
    "sessionId": "session123",
    "statsDate": "2024-01-15",
    "totalEvents": 25,
    "activeEvents": 20,
    "cancelledEvents": 2,
    "completedEvents": 3,
    "totalHolidays": 10,
    "totalEventsCount": 8,
    "totalMeetings": 7,
    "upcomingEvents": 5,
    "overdueEvents": 1,
    "eventTypeStats": [
      {
        "eventType": "HOLIDAY",
        "count": 10,
        "activeCount": 10,
        "cancelledCount": 0,
        "completedCount": 0
      }
    ],
    "audienceTypeStats": [
      {
        "audienceType": "SCHOOL_WIDE",
        "count": 15,
        "activeCount": 12,
        "cancelledCount": 1,
        "completedCount": 2
      }
    ]
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 21. Generate Calendar Report (School Admin Only)
**POST** `/api/calendar/reports/generate`

Generates a calendar report with optional filtering.

#### Request Body
```json
{
  "sessionId": "session123",
  "eventType": "HOLIDAY",
  "audienceType": "SCHOOL_WIDE",
  "reportStartDate": "2024-01-01",
  "reportEndDate": "2024-12-31",
  "reportFormat": "JSON",
  "includeDetails": true
}
```

#### Response
```json
{
  "success": true,
  "message": "Calendar report generated successfully",
  "data": {
    "reportId": "report123456789",
    "reportType": "CALENDAR_EVENTS",
    "reportFormat": "JSON",
    "generatedDate": "2024-01-15",
    "generatedBy": "user123",
    "schoolId": "school123",
    "sessionId": "session123",
    "reportStartDate": "2024-01-01",
    "reportEndDate": "2024-12-31",
    "totalEvents": 10,
    "totalHolidays": 10,
    "totalEventsCount": 0,
    "totalMeetings": 0,
    "reportData": {
      "events": [...],
      "totalElements": 10,
      "totalPages": 1,
      "currentPage": 0,
      "pageSize": 20,
      "hasNext": false,
      "hasPrevious": false
    }
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 22. Get Recurring Events
**GET** `/api/calendar/events/recurring`

Retrieves all recurring calendar events.

## Sample Test Payloads

### Create Holiday
```json
{
  "title": "Independence Day",
  "description": "National holiday - Independence Day",
  "eventType": "HOLIDAY",
  "startDate": "2024-08-15",
  "endDate": "2024-08-15",
  "isAllDay": true,
  "audienceType": "SCHOOL_WIDE"
}
```

### Create Meeting
```json
{
  "title": "PTA Meeting",
  "description": "Parent-Teacher Association monthly meeting",
  "eventType": "MEETING",
  "startDate": "2024-02-15",
  "endDate": "2024-02-15",
  "startTime": "18:00:00",
  "endTime": "20:00:00",
  "isAllDay": false,
  "audienceType": "SCHOOL_WIDE",
  "location": "School Auditorium",
  "organizerName": "PTA Committee",
  "organizerContact": "pta@school.com",
  "reminderMinutes": 60
}
```

### Create Class-Specific Event
```json
{
  "title": "Class 10A Field Trip",
  "description": "Educational field trip to science museum",
  "eventType": "EVENT",
  "startDate": "2024-03-20",
  "endDate": "2024-03-20",
  "startTime": "09:00:00",
  "endTime": "15:00:00",
  "isAllDay": false,
  "audienceType": "CLASS_SPECIFIC",
  "targetClassId": "class10a123",
  "location": "Science Museum",
  "organizerName": "Class Teacher",
  "organizerContact": "teacher@school.com"
}
```

### Create Recurring Event
```json
{
  "title": "Weekly Staff Meeting",
  "description": "Weekly staff coordination meeting",
  "eventType": "MEETING",
  "startDate": "2024-01-15",
  "endDate": "2024-01-15",
  "startTime": "16:00:00",
  "endTime": "17:00:00",
  "isAllDay": false,
  "audienceType": "TEACHER_SPECIFIC",
  "location": "Conference Room",
  "organizerName": "Principal",
  "organizerContact": "principal@school.com",
  "recurrencePattern": "WEEKLY",
  "recurrenceEndDate": "2024-12-31"
}
```

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Failed to create calendar event: Event title is required",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

### 401 Unauthorized
```json
{
  "success": false,
  "message": "Invalid or missing JWT token",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

### 403 Forbidden
```json
{
  "success": false,
  "message": "Access denied to this calendar event",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Failed to retrieve calendar event: Calendar event not found",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

## Testing with Mock Data

Since the Students and Teachers modules are still in development, you can test the Calendar APIs using mock IDs:

### Mock IDs for Testing
- `schoolId`: Use the school ID from your JWT token
- `sessionId`: "session123" (or any 32-character string)
- `classId`: "class10a123" (or any 32-character string)
- `teacherId`: "teacher123" (or any 32-character string)
- `studentId`: "student123" (or any 32-character string)

### Testing Steps
1. Login as a school admin to get JWT token
2. Use the token in Authorization header
3. Test creating events with different types and audience types
4. Test filtering and searching functionality
5. Test role-based access (try accessing with different user roles)

## Database Schema

The calendar events are stored in the `calendar_events` table with the following key fields:
- `event_id`: Primary key (32-char UUID)
- `school_id`: Foreign key to schools table
- `session_id`: Optional foreign key to academic_sessions table
- `title`: Event title
- `description`: Event description
- `event_type`: HOLIDAY, EVENT, or MEETING
- `start_date`, `end_date`: Event dates
- `start_time`, `end_time`: Optional event times
- `audience_type`: Target audience type
- `target_class_id`, `target_teacher_id`, `target_student_id`: Optional target IDs
- `status`: ACTIVE, CANCELLED, or COMPLETED
- `created_by`: User ID who created the event

## Notes
- All dates should be in YYYY-MM-DD format
- All times should be in HH:MM:SS format
- The module is designed to work independently of Students/Teachers modules
- Role-based access control ensures data security and proper permissions
- Multi-tenant architecture ensures school data isolation
