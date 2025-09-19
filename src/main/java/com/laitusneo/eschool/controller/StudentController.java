package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.dto.student.StudentDtos.*;
import com.laitusneo.eschool.entity.Student;
import com.laitusneo.eschool.service.StudentService;
import com.laitusneo.eschool.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Student Management", description = "APIs for managing students")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;

    // ==================== STUDENT REGISTRATION & MANAGEMENT ====================

    @PostMapping("/register")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Register a new student", description = "Register a new student in the school. Only SCHOOL_ADMIN can perform this operation.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Student registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied - SCHOOL_ADMIN role required"),
        @ApiResponse(responseCode = "409", description = "Student with admission number already exists")
    })
    public ResponseEntity<StudentResponse> registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request) {
        
        log.info("Registering new student for school: {}", request.getSchoolId());
        
        // Validate school access
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        if (!currentSchoolId.equals(request.getSchoolId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        StudentResponse response = studentService.registerStudent(request);
        log.info("Student registered successfully with ID: {}", response.getStudentId());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{studentId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Update student information", description = "Update student profile information. Only SCHOOL_ADMIN can perform this operation.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Student updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied - SCHOOL_ADMIN role required"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentResponse> updateStudent(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Valid @RequestBody StudentUpdateRequest request) {
        
        log.info("Updating student: {}", studentId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentResponse response = studentService.updateStudent(studentId, currentSchoolId, request);
        
        log.info("Student updated successfully: {}", studentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get student by ID", description = "Retrieve student information by ID. SCHOOL_ADMIN and TEACHER can view any student, STUDENT can only view their own profile.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Student found"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentResponse> getStudent(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        log.info("Fetching student: {}", studentId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentResponse response = studentService.getStudentById(studentId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admission/{admissionNumber}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get student by admission number", description = "Retrieve student information by admission number.")
    public ResponseEntity<StudentResponse> getStudentByAdmissionNumber(
            @Parameter(description = "Admission Number") @PathVariable String admissionNumber) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentResponse response = studentService.getStudentByAdmissionNumber(admissionNumber, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/code/{studentCode}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get student by student code", description = "Retrieve student information by student code.")
    public ResponseEntity<StudentResponse> getStudentByCode(
            @Parameter(description = "Student Code") @PathVariable String studentCode) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentResponse response = studentService.getStudentByStudentCode(studentCode, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{studentId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Delete student", description = "Delete a student record. Only SCHOOL_ADMIN can perform this operation.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Student deleted successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied - SCHOOL_ADMIN role required"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        log.info("Deleting student: {}", studentId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        studentService.deleteStudent(studentId, currentSchoolId);
        
        log.info("Student deleted successfully: {}", studentId);
        return ResponseEntity.noContent().build();
    }

    // ==================== STUDENT ENROLLMENT MANAGEMENT ====================

    @PostMapping("/enroll")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Enroll student in class", description = "Enroll a student in a specific class for an academic year.")
    public ResponseEntity<StudentEnrollmentResponse> enrollStudent(
            @Valid @RequestBody StudentEnrollmentRequest request) {
        
        log.info("Enrolling student: {} in class: {}", request.getStudentId(), request.getClassId());
        
        StudentEnrollmentResponse response = studentService.enrollStudent(request);
        
        log.info("Student enrolled successfully: {}", response.getEnrollmentId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/enrollment/{enrollmentId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Update student enrollment", description = "Update student enrollment details.")
    public ResponseEntity<StudentEnrollmentResponse> updateEnrollment(
            @Parameter(description = "Enrollment ID") @PathVariable String enrollmentId,
            @Valid @RequestBody StudentEnrollmentRequest request) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentEnrollmentResponse response = studentService.updateEnrollment(enrollmentId, currentSchoolId, request);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{studentId}/enrollment-history")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get student enrollment history", description = "Get complete enrollment history for a student.")
    public ResponseEntity<List<StudentEnrollmentResponse>> getEnrollmentHistory(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<StudentEnrollmentResponse> response = studentService.getStudentEnrollmentHistory(studentId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{studentId}/current-enrollment")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get current enrollment", description = "Get current active enrollment for a student.")
    public ResponseEntity<StudentEnrollmentResponse> getCurrentEnrollment(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentEnrollmentResponse response = studentService.getCurrentEnrollment(studentId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    // ==================== STUDENT LISTING & SEARCH ====================

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students with filters", description = "Get paginated list of students with various filters.")
    public ResponseEntity<StudentListResponse> getStudents(
            @Parameter(description = "School ID") @RequestParam(required = false) String schoolId,
            @Parameter(description = "Class ID") @RequestParam(required = false) String classId,
            @Parameter(description = "Section ID") @RequestParam(required = false) String sectionId,
            @Parameter(description = "Academic Year") @RequestParam(required = false) Year academicYear,
            @Parameter(description = "Gender") @RequestParam(required = false) String gender,
            @Parameter(description = "Status") @RequestParam(required = false) String status,
            @Parameter(description = "Religion") @RequestParam(required = false) String religion,
            @Parameter(description = "Village/City") @RequestParam(required = false) String guardianCity,
            @Parameter(description = "Caste Category") @RequestParam(required = false) String casteCategory,
            @Parameter(description = "Fee Category") @RequestParam(required = false) String feeCategory,
            @Parameter(description = "Has Scholarship") @RequestParam(required = false) Boolean hasScholarship,
            @Parameter(description = "Transportation Mode") @RequestParam(required = false) String transportationMode,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "firstName") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "ASC") String sortDirection,
            @Parameter(description = "Search term") @RequestParam(required = false) String searchTerm) {
        
        String currentSchoolId = schoolId != null ? schoolId : SecurityUtil.getCurrentUserSchoolId();
        
        StudentFilterRequest filterRequest = StudentFilterRequest.builder()
                .schoolId(currentSchoolId)
                .classId(classId)
                .sectionId(sectionId)
                .academicYear(academicYear)
                .gender(gender != null ? Student.Gender.valueOf(gender) : null)
                .status(status != null ? Student.Status.valueOf(status) : null)
                .religion(religion)
                .guardianCity(guardianCity)
                .casteCategory(casteCategory != null ? Student.CasteCategory.valueOf(casteCategory) : null)
                .feeCategory(feeCategory)
                .hasScholarship(hasScholarship)
                .transportationMode(transportationMode != null ? Student.TransportationMode.valueOf(transportationMode) : null)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .searchTerm(searchTerm)
                .build();
        
        StudentListResponse response = studentService.getStudents(currentSchoolId, filterRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Search students", description = "Search students by name, admission number, or student code.")
    public ResponseEntity<StudentListResponse> searchStudents(
            @Parameter(description = "Search term") @RequestParam String searchTerm,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentListResponse response = studentService.searchStudents(currentSchoolId, searchTerm, page, size);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students by class", description = "Get all students enrolled in a specific class.")
    public ResponseEntity<List<StudentSummaryResponse>> getStudentsByClass(
            @Parameter(description = "Class ID") @PathVariable String classId,
            @Parameter(description = "Academic Year") @RequestParam Year academicYear) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<StudentSummaryResponse> response = studentService.getStudentsByClass(classId, currentSchoolId, academicYear);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get active students", description = "Get all active students in the school.")
    public ResponseEntity<List<StudentSummaryResponse>> getActiveStudents() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<StudentSummaryResponse> response = studentService.getActiveStudents(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    // ==================== STUDENT REPORTS ====================

    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Generate student report", description = "Generate comprehensive student report with filters.")
    public ResponseEntity<StudentReportResponse> generateStudentReport(
            @Parameter(description = "School ID") @RequestParam(required = false) String schoolId,
            @Parameter(description = "Class ID") @RequestParam(required = false) String classId,
            @Parameter(description = "Section ID") @RequestParam(required = false) String sectionId,
            @Parameter(description = "Academic Year") @RequestParam(required = false) Year academicYear,
            @Parameter(description = "Gender") @RequestParam(required = false) String gender,
            @Parameter(description = "Status") @RequestParam(required = false) String status,
            @Parameter(description = "Religion") @RequestParam(required = false) String religion,
            @Parameter(description = "Village/City") @RequestParam(required = false) String guardianCity,
            @Parameter(description = "Caste Category") @RequestParam(required = false) String casteCategory,
            @Parameter(description = "Fee Category") @RequestParam(required = false) String feeCategory,
            @Parameter(description = "Has Scholarship") @RequestParam(required = false) Boolean hasScholarship,
            @Parameter(description = "Transportation Mode") @RequestParam(required = false) String transportationMode) {
        
        String currentSchoolId = schoolId != null ? schoolId : SecurityUtil.getCurrentUserSchoolId();
        
        StudentFilterRequest filterRequest = StudentFilterRequest.builder()
                .schoolId(currentSchoolId)
                .classId(classId)
                .sectionId(sectionId)
                .academicYear(academicYear)
                .gender(gender != null ? Student.Gender.valueOf(gender) : null)
                .status(status != null ? Student.Status.valueOf(status) : null)
                .religion(religion)
                .guardianCity(guardianCity)
                .casteCategory(casteCategory != null ? Student.CasteCategory.valueOf(casteCategory) : null)
                .feeCategory(feeCategory)
                .hasScholarship(hasScholarship)
                .transportationMode(transportationMode != null ? Student.TransportationMode.valueOf(transportationMode) : null)
                .build();
        
        StudentReportResponse response = studentService.generateStudentReport(currentSchoolId, filterRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/gender/{gender}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students by gender", description = "Get students filtered by gender.")
    public ResponseEntity<StudentReportResponse> getStudentsByGender(
            @Parameter(description = "Gender") @PathVariable String gender) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentReportResponse response = studentService.getStudentsByGender(currentSchoolId, gender);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/religion/{religion}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students by religion", description = "Get students filtered by religion.")
    public ResponseEntity<StudentReportResponse> getStudentsByReligion(
            @Parameter(description = "Religion") @PathVariable String religion) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentReportResponse response = studentService.getStudentsByReligion(currentSchoolId, religion);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/village/{village}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students by village", description = "Get students filtered by village/city.")
    public ResponseEntity<StudentReportResponse> getStudentsByVillage(
            @Parameter(description = "Village/City") @PathVariable String village) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentReportResponse response = studentService.getStudentsByVillage(currentSchoolId, village);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/scholarship")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students with scholarship", description = "Get all students who have scholarships.")
    public ResponseEntity<StudentReportResponse> getStudentsWithScholarship() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentReportResponse response = studentService.getStudentsWithScholarship(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/status/{status}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students by status", description = "Get students filtered by status.")
    public ResponseEntity<StudentReportResponse> getStudentsByStatus(
            @Parameter(description = "Status") @PathVariable String status) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentReportResponse response = studentService.getStudentsByStatus(currentSchoolId, status);
        
        return ResponseEntity.ok(response);
    }

    // ==================== RFID CARD MANAGEMENT ====================

    @PostMapping("/{studentId}/rfid-card")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Assign RFID card", description = "Assign RFID card to a student for attendance automation.")
    public ResponseEntity<StudentResponse> assignRfidCard(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Parameter(description = "RFID Card Number") @RequestParam String rfidCardNumber) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentResponse response = studentService.assignRfidCard(studentId, currentSchoolId, rfidCardNumber);
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{studentId}/rfid-card")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Remove RFID card", description = "Remove RFID card from a student.")
    public ResponseEntity<StudentResponse> removeRfidCard(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentResponse response = studentService.removeRfidCard(studentId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rfid/{rfidCardNumber}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get student by RFID card", description = "Find student by RFID card number.")
    public ResponseEntity<StudentResponse> getStudentByRfidCard(
            @Parameter(description = "RFID Card Number") @PathVariable String rfidCardNumber) {
        
        StudentResponse response = studentService.getStudentByRfidCard(rfidCardNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/without-rfid")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students without RFID cards", description = "Get all students who don't have RFID cards assigned.")
    public ResponseEntity<List<StudentSummaryResponse>> getStudentsWithoutRfidCards() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<StudentSummaryResponse> response = studentService.getStudentsWithoutRfidCards(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    // ==================== STATISTICS ====================

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get student statistics", description = "Get comprehensive student statistics for the school.")
    public ResponseEntity<StudentReportSummary> getStudentStatistics() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentReportSummary response = studentService.getStudentStatistics(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics/year/{academicYear}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get student statistics by year", description = "Get student statistics for a specific academic year.")
    public ResponseEntity<StudentReportSummary> getStudentStatisticsByYear(
            @Parameter(description = "Academic Year") @PathVariable Year academicYear) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentReportSummary response = studentService.getStudentStatisticsByAcademicYear(currentSchoolId, academicYear);
        
        return ResponseEntity.ok(response);
    }

    // ==================== VALIDATION ====================

    @GetMapping("/validate/admission-number/{admissionNumber}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Check admission number availability", description = "Check if admission number is available.")
    public ResponseEntity<Boolean> checkAdmissionNumberAvailability(
            @Parameter(description = "Admission Number") @PathVariable String admissionNumber) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        boolean isAvailable = studentService.isAdmissionNumberAvailable(admissionNumber, currentSchoolId);
        
        return ResponseEntity.ok(isAvailable);
    }

    @GetMapping("/validate/student-code/{studentCode}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Check student code availability", description = "Check if student code is available.")
    public ResponseEntity<Boolean> checkStudentCodeAvailability(
            @Parameter(description = "Student Code") @PathVariable String studentCode) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        boolean isAvailable = studentService.isStudentCodeAvailable(studentCode, currentSchoolId);
        
        return ResponseEntity.ok(isAvailable);
    }

    @GetMapping("/validate/rfid/{rfidCardNumber}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Check RFID card availability", description = "Check if RFID card number is available.")
    public ResponseEntity<Boolean> checkRfidCardAvailability(
            @Parameter(description = "RFID Card Number") @PathVariable String rfidCardNumber) {
        
        boolean isAvailable = studentService.isRfidCardAvailable(rfidCardNumber);
        return ResponseEntity.ok(isAvailable);
    }
}
