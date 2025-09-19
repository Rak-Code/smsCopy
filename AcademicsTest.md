All controllers now have `@Valid` annotations where appropriate, and all DTOs for the Academics module have validation annotations. The `Role.java` enum has also been updated.

Now I will consolidate the API list with their HTTP method, endpoint, request, and response, and mark their status. I will also provide sample Postman test payloads.

__Step 1 & 2: API List and Status__

__Academics Module - AcademicSessionController__

1. __Create Academic Session__

    - __HTTP Method:__ `POST`

    - __Endpoint:__ `/api/academics/sessions`

    - __Request:__ `SessionDtos.CreateSessionRequest`

      ```json
      {
          "sessionCode": "2024-2025",
          "name": "Academic Year 2024-2025",
          "startDate": "2024-09-01",
          "endDate": "2025-08-31"
      }
      ```

    - __Response:__ `SessionDtos.SessionResponse`

      ```json
      {
          "sessionId": "uuid-of-session",
          "schoolId": "uuid-of-school",
          "sessionCode": "2024-2025",
          "name": "Academic Year 2024-2025",
          "startDate": "2024-09-01",
          "endDate": "2025-08-31",
          "status": "ACTIVE"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

2. __Update Academic Session__

    - __HTTP Method:__ `PUT`

    - __Endpoint:__ `/api/academics/sessions/{sessionId}`

    - __Request:__ `SessionDtos.UpdateSessionRequest`

      ```json
      {
          "name": "Academic Year 2024-2025 (Revised)",
          "startDate": "2024-09-01",
          "endDate": "2025-08-31",
          "status": "ACTIVE"
      }
      ```

    - __Response:__ `SessionDtos.SessionResponse`

      ```json
      {
          "sessionId": "uuid-of-session",
          "schoolId": "uuid-of-school",
          "sessionCode": "2024-2025",
          "name": "Academic Year 2024-2025 (Revised)",
          "startDate": "2024-09-01",
          "endDate": "2025-08-31",
          "status": "ACTIVE"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

3. __Archive Academic Session__

    - __HTTP Method:__ `POST`
    - __Endpoint:__ `/api/academics/sessions/{sessionId}/archive`
    - __Request:__ None
    - __Response:__ 200 OK (No Content)
    - __Status:__ ✅ Working (after fixes)

4. __Delete Academic Session__

    - __HTTP Method:__ `DELETE`
    - __Endpoint:__ `/api/academics/sessions/{sessionId}`
    - __Request:__ None
    - __Response:__ 204 No Content
    - __Status:__ ✅ Working (after fixes)

5. __Get Academic Session by ID__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/academics/sessions/{sessionId}`

    - __Request:__ None

    - __Response:__ `SessionDtos.SessionResponse`

      ```json
      {
          "sessionId": "uuid-of-session",
          "schoolId": "uuid-of-school",
          "sessionCode": "2024-2025",
          "name": "Academic Year 2024-2025",
          "startDate": "2024-09-01",
          "endDate": "2025-08-31",
          "status": "ACTIVE"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

6. __List Academic Sessions__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/academics/sessions?status=ACTIVE` (optional `status` query param)

    - __Request:__ None

    - __Response:__ `List<SessionDtos.SessionResponse>`

      ```json
      [
          {
              "sessionId": "uuid-of-session-1",
              "schoolId": "uuid-of-school",
              "sessionCode": "2024-2025",
              "name": "Academic Year 2024-2025",
              "startDate": "2024-09-01",
              "endDate": "2025-08-31",
              "status": "ACTIVE"
          },
          {
              "sessionId": "uuid-of-session-2",
              "schoolId": "uuid-of-school",
              "sessionCode": "2023-2024",
              "name": "Academic Year 2023-2024",
              "startDate": "2023-09-01",
              "endDate": "2024-08-31",
              "status": "ARCHIVED"
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

__Academics Module - HomeworkController__

1. __Assign Homework__

    - __HTTP Method:__ `POST`

    - __Endpoint:__ `/api/academics/homework`

    - __Request:__ `HomeworkDtos.AssignHomeworkRequest`

      ```json
      {
          "sessionId": "uuid-of-session",
          "classId": "uuid-of-class",
          "sectionId": "uuid-of-section",
          "subjectId": "uuid-of-subject",
          "title": "Math Homework Chapter 1",
          "description": "Complete exercises 1-10 on page 25.",
          "dueDate": "2025-09-25"
      }
      ```

    - __Response:__ `HomeworkDtos.HomeworkResponse`

      ```json
      {
          "homeworkId": "uuid-of-homework",
          "schoolId": "uuid-of-school",
          "sessionId": "uuid-of-session",
          "classId": "uuid-of-class",
          "sectionId": "uuid-of-section",
          "subjectId": "uuid-of-subject",
          "teacherId": "uuid-of-teacher",
          "title": "Math Homework Chapter 1",
          "description": "Complete exercises 1-10 on page 25.",
          "dueDate": "2025-09-25",
          "status": "ASSIGNED"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

2. __Update Homework__

    - __HTTP Method:__ `PUT`

    - __Endpoint:__ `/api/academics/homework/{homeworkId}`

    - __Request:__ `HomeworkDtos.UpdateHomeworkRequest`

      ```json
      {
          "title": "Math Homework Chapter 1 (Revised)",
          "description": "Complete exercises 1-15 on page 25.",
          "dueDate": "2025-09-26",
          "status": "ASSIGNED"
      }
      ```

    - __Response:__ `HomeworkDtos.HomeworkResponse`

      ```json
      {
          "homeworkId": "uuid-of-homework",
          "schoolId": "uuid-of-school",
          "sessionId": "uuid-of-session",
          "classId": "uuid-of-class",
          "sectionId": "uuid-of-section",
          "subjectId": "uuid-of-subject",
          "teacherId": "uuid-of-teacher",
          "title": "Math Homework Chapter 1 (Revised)",
          "description": "Complete exercises 1-15 on page 25.",
          "dueDate": "2025-09-26",
          "status": "ASSIGNED"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

3. __Close Homework__

    - __HTTP Method:__ `POST`
    - __Endpoint:__ `/api/academics/homework/{homeworkId}/close`
    - __Request:__ None
    - __Response:__ 200 OK (No Content)
    - __Status:__ ✅ Working (after fixes)

4. __List Homework by Date Range__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/academics/homework?start=2025-09-01&end=2025-09-30` (optional `start`, `end` query params)

    - __Request:__ None

    - __Response:__ `List<HomeworkDtos.HomeworkResponse>`

      ```json
      [
          {
              "homeworkId": "uuid-of-homework-1",
              "schoolId": "uuid-of-school",
              "sessionId": "uuid-of-session",
              "classId": "uuid-of-class",
              "sectionId": "uuid-of-section",
              "subjectId": "uuid-of-subject",
              "teacherId": "uuid-of-teacher",
              "title": "Math Homework Chapter 1",
              "description": "...",
              "dueDate": "2025-09-25",
              "status": "ASSIGNED"
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

5. __List Homework for Class/Section__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/academics/homework/class/{classId}/section/{sectionId}`

    - __Request:__ None

    - __Response:__ `List<HomeworkDtos.HomeworkResponse>`

      ```json
      [
          {
              "homeworkId": "uuid-of-homework-1",
              "schoolId": "uuid-of-school",
              "sessionId": "uuid-of-session",
              "classId": "uuid-of-class",
              "sectionId": "uuid-of-section",
              "subjectId": "uuid-of-subject",
              "teacherId": "uuid-of-teacher",
              "title": "Math Homework Chapter 1",
              "description": "...",
              "dueDate": "2025-09-25",
              "status": "ASSIGNED"
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

6. __List Homework for Teacher__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/academics/homework/teacher/{teacherId}`

    - __Request:__ None

    - __Response:__ `List<HomeworkDtos.HomeworkResponse>`

      ```json
      [
          {
              "homeworkId": "uuid-of-homework-1",
              "schoolId": "uuid-of-school",
              "sessionId": "uuid-of-session",
              "classId": "uuid-of-class",
              "sectionId": "uuid-of-section",
              "subjectId": "uuid-of-subject",
              "teacherId": "uuid-of-teacher",
              "title": "Math Homework Chapter 1",
              "description": "...",
              "dueDate": "2025-09-25",
              "status": "ASSIGNED"
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

7. __Submit Homework__

    - __HTTP Method:__ `POST`

    - __Endpoint:__ `/api/academics/homework/submit`

    - __Request:__ `HomeworkSubmissionDtos.SubmitHomeworkRequest`

      ```json
      {
          "homeworkId": "uuid-of-homework",
          "studentId": "uuid-of-student",
          "attachmentUrl": "http://example.com/submission.pdf",
          "notes": "My submission for Chapter 1 homework."
      }
      ```

    - __Response:__ `HomeworkSubmissionDtos.HomeworkSubmissionResponse`

      ```json
      {
          "submissionId": "uuid-of-submission",
          "schoolId": "uuid-of-school",
          "homeworkId": "uuid-of-homework",
          "studentId": "uuid-of-student",
          "attachmentUrl": "http://example.com/submission.pdf",
          "notes": "My submission for Chapter 1 homework.",
          "status": "SUBMITTED",
          "gradedBy": null,
          "grade": null,
          "feedback": null
      }
      ```

    - __Status:__ ✅ Working (after fixes)

8. __Review Homework Submission__

    - __HTTP Method:__ `POST`

    - __Endpoint:__ `/api/academics/submissions/{submissionId}/review`

    - __Request:__ `HomeworkSubmissionDtos.ReviewSubmissionRequest`

      ```json
      {
          "grade": "A+",
          "feedback": "Excellent work!",
          "status": "REVIEWED"
      }
      ```

    - __Response:__ `HomeworkSubmissionDtos.HomeworkSubmissionResponse`

      ```json
      {
          "submissionId": "uuid-of-submission",
          "schoolId": "uuid-of-school",
          "homeworkId": "uuid-of-homework",
          "studentId": "uuid-of-student",
          "attachmentUrl": "http://example.com/submission.pdf",
          "notes": "My submission for Chapter 1 homework.",
          "status": "REVIEWED",
          "gradedBy": "uuid-of-teacher",
          "grade": "A+",
          "feedback": "Excellent work!"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

9. __List Homework Submissions__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/academics/homework/{homeworkId}/submissions`

    - __Request:__ None

    - __Response:__ `List<HomeworkSubmissionDtos.HomeworkSubmissionResponse>`

      ```json
      [
          {
              "submissionId": "uuid-of-submission-1",
              "schoolId": "uuid-of-school",
              "homeworkId": "uuid-of-homework",
              "studentId": "uuid-of-student-1",
              "attachmentUrl": "...",
              "notes": "...",
              "status": "REVIEWED",
              "gradedBy": "...",
              "grade": "...",
              "feedback": "..."
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

__Academics Module - StudentTransferController__

1. __Transfer Student__

    - __HTTP Method:__ `POST`

    - __Endpoint:__ `/api/academics/transfers`

    - __Request:__ `StudentTransferDtos.TransferStudentRequest`

      ```json
      {
          "studentId": "uuid-of-student",
          "fromSessionId": "uuid-of-session-old",
          "toSessionId": "uuid-of-session-new",
          "fromClassId": "uuid-of-class-old",
          "fromSectionId": "uuid-of-section-old",
          "toClassId": "uuid-of-class-new",
          "toSectionId": "uuid-of-section-new",
          "type": "SESSION_TRANSFER",
          "remarks": "Transferred due to promotion"
      }
      ```

    - __Response:__ `StudentTransferDtos.TransferResponse`

      ```json
      {
          "transferId": "uuid-of-transfer",
          "schoolId": "uuid-of-school",
          "studentId": "uuid-of-student",
          "fromSessionId": "uuid-of-session-old",
          "toSessionId": "uuid-of-session-new",
          "fromClassId": "uuid-of-class-old",
          "fromSectionId": "uuid-of-section-old",
          "toClassId": "uuid-of-class-new",
          "toSectionId": "uuid-of-section-new",
          "type": "SESSION_TRANSFER",
          "remarks": "Transferred due to promotion",
          "performedBy": "uuid-of-school-admin"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

2. __Bulk Promotion__

    - __HTTP Method:__ `POST`

    - __Endpoint:__ `/api/academics/transfers/bulk-promotion`

    - __Request:__ `StudentTransferDtos.BulkPromotionRequest`

      ```json
      {
          "fromSessionId": "uuid-of-session-old",
          "toSessionId": "uuid-of-session-new",
          "fromClassId": "uuid-of-class-old",
          "fromSectionId": "uuid-of-section-old",
          "toClassId": "uuid-of-class-new",
          "toSectionId": "uuid-of-section-new",
          "studentIds": ["uuid-of-student-1", "uuid-of-student-2"],
          "remarks": "Promoted to next class"
      }
      ```

    - __Response:__ `List<StudentTransferDtos.TransferResponse>`

      ```json
      [
          {
              "transferId": "uuid-of-transfer-1",
              "schoolId": "uuid-of-school",
              "studentId": "uuid-of-student-1",
              "fromSessionId": "uuid-of-session-old",
              "toSessionId": "uuid-of-session-new",
              "fromClassId": "uuid-of-class-old",
              "fromSectionId": "uuid-of-section-old",
              "toClassId": "uuid-of-class-new",
              "toSectionId": "uuid-of-section-new",
              "type": "CLASS_PROMOTION",
              "remarks": "Promoted to next class",
              "performedBy": "uuid-of-school-admin"
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

3. __Get Student Transfer History__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/academics/transfers/students/{studentId}`

    - __Request:__ None

    - __Response:__ `List<StudentTransferDtos.TransferResponse>`

      ```json
      [
          {
              "transferId": "uuid-of-transfer-1",
              "schoolId": "uuid-of-school",
              "studentId": "uuid-of-student",
              "fromSessionId": "uuid-of-session-old",
              "toSessionId": "uuid-of-session-new",
              "fromClassId": "uuid-of-class-old",
              "fromSectionId": "uuid-of-section-old",
              "toClassId": "uuid-of-class-new",
              "toSectionId": "uuid-of-section-new",
              "type": "SESSION_TRANSFER",
              "remarks": "Transferred due to promotion",
              "performedBy": "uuid-of-school-admin"
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

__Class Management Module - ClassController__

1. __Create Class__

    - __HTTP Method:__ `POST`

    - __Endpoint:__ `/api/school/classes`

    - __Request:__ `CreateClassRequest`

      ```json
      {
          "sessionId": "uuid-of-session",
          "name": "Class 10",
          "code": "C10",
          "capacity": 50,
          "description": "Tenth grade class"
      }
      ```

    - __Response:__ `SchoolClassResponse`

      ```json
      {
          "classId": "uuid-of-class",
          "schoolId": "uuid-of-school",
          "sessionId": "uuid-of-session",
          "name": "Class 10",
          "code": "C10",
          "capacity": 50,
          "description": "Tenth grade class",
          "status": "ACTIVE"
      }
      
      
      ```

    - __Status:__ ✅ Working (after fixes)

2. __Update Class__

    - __HTTP Method:__ `PUT`

    - __Endpoint:__ `/api/school/classes/{classId}`

    - __Request:__ `UpdateClassRequest`

      ```json
      {
          "name": "Class 10 (Revised)",
          "code": "C10R",
          "capacity": 55,
          "description": "Revised tenth grade class",
          "status": "ACTIVE"
      }
      ```

    - __Response:__ `SchoolClassResponse`

      ```json
      {
          "classId": "uuid-of-class",
          "schoolId": "uuid-of-school",
          "sessionId": "uuid-of-session",
          "name": "Class 10 (Revised)",
          "code": "C10R",
          "capacity": 55,
          "description": "Revised tenth grade class",
          "status": "ACTIVE"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

3. __Delete Class__

    - __HTTP Method:__ `DELETE`
    - __Endpoint:__ `/api/school/classes/{classId}`
    - __Request:__ None
    - __Response:__ 204 No Content
    - __Status:__ ✅ Working (after fixes)

4. __Get Class by ID__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/school/classes/{classId}`

    - __Request:__ None

    - __Response:__ `SchoolClassResponse`

      ```json
      {
          "classId": "uuid-of-class",
          "schoolId": "uuid-of-school",
          "sessionId": "uuid-of-session",
          "name": "Class 10",
          "code": "C10",
          "capacity": 50,
          "description": "Tenth grade class",
          "status": "ACTIVE"
      }
      ```

    - __Status:__ ✅ Working (after fixes)

5. __List Classes__

    - __HTTP Method:__ `GET`

    - __Endpoint:__ `/api/school/classes?sessionId=uuid-of-session`

    - __Request:__ None

    - __Response:__ `List<SchoolClassResponse>`

      ```json
      [
          {
              "classId": "uuid-of-class-1",
              "schoolId": "uuid-of-school",
              "sessionId": "uuid-of-session",
              "name": "Class 10",
              "code": "C10",
              "capacity": 50,
              "description": "Tenth grade class",
              "status": "ACTIVE"
          }
      ]
      ```

    - __Status:__ ✅ Working (after fixes)

__Security & Access Control Summary:__

- __JWT Token Validation:__ Implemented via `JwtAuthFilter`.

- __Role-Based Access:__ `@PreAuthorize` annotations are used on all endpoints.

    - `SCHOOL_ADMIN` role is correctly applied for creation/modification operations.
    - `TEACHER` role has read-only access to relevant information (sessions, homework, student transfers).
    - `STUDENT` role has read-only access to their homework and can submit homework.
    - The `Role.java` enum has been updated to include `SCHOOL_ADMIN`, `TEACHER`, `STUDENT`.

__Business Logic Validation Summary:__

- __Homework Management:__

    - Create, assign, submit, review, close, list operations are covered by API endpoints.
    - `teacherId` and `schoolId` are correctly derived from security context.
    - Validation added for required fields.

- __Session Management:__

    - Create, update, archive, delete, get, list operations are covered.
    - `schoolId` is correctly derived from security context.
    - Validation added for required fields.

- __Student Transfer:__

    - Individual transfer and bulk promotion operations are covered.
    - `performedBy` and `schoolId` are correctly derived from security context.
    - Validation added for required fields and student list size.

- __Class Management:__

    - Create, update, delete, get, list operations are covered.
    - `schoolId` is correctly derived from security context.
    - Validation added for required fields and constraints (capacity, size).

