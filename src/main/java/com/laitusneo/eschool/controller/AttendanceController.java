package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.dto.student.AttendanceDtos.*;
import com.laitusneo.eschool.entity.Attendance;
import com.laitusneo.eschool.service.AttendanceService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Attendance Management", description = "APIs for managing student attendance")
@SecurityRequirement(name = "bearerAuth")
public class AttendanceController {

    private final AttendanceService attendanceService;

    // ==================== ATTENDANCE MARKING ====================

    @PostMapping("/mark")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Mark attendance", description = "Mark attendance for a student. SCHOOL_ADMIN and TEACHER can mark attendance.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Attendance marked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "409", description = "Attendance already marked for this date")
    })
    public ResponseEntity<AttendanceResponse> markAttendance(
            @Valid @RequestBody AttendanceMarkRequest request) {
        
        log.info("Marking attendance for student: {} on date: {}", request.getStudentId(), request.getAttendanceDate());
        
        String currentUserId = SecurityUtil.getCurrentUserId();
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        
        AttendanceResponse response = attendanceService.markAttendance(request, currentUserId, currentSchoolId);
        
        log.info("Attendance marked successfully with ID: {}", response.getAttendanceId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/bulk-mark")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Mark bulk attendance", description = "Mark attendance for multiple students in a class.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Bulk attendance marked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<BulkAttendanceResponse> markBulkAttendance(
            @Valid @RequestBody BulkAttendanceMarkRequest request) {
        
        log.info("Marking bulk attendance for class: {} on date: {}", request.getClassId(), request.getAttendanceDate());
        
        String currentUserId = SecurityUtil.getCurrentUserId();
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        
        BulkAttendanceResponse response = attendanceService.markBulkAttendance(request, currentUserId, currentSchoolId);
        
        log.info("Bulk attendance marked successfully for {} students", response.getSuccessfullyMarked());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{attendanceId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Update attendance", description = "Update existing attendance record.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Attendance updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied"),
        @ApiResponse(responseCode = "404", description = "Attendance record not found")
    })
    public ResponseEntity<AttendanceResponse> updateAttendance(
            @Parameter(description = "Attendance ID") @PathVariable String attendanceId,
            @Valid @RequestBody AttendanceUpdateRequest request) {
        
        log.info("Updating attendance: {}", attendanceId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceResponse response = attendanceService.updateAttendance(attendanceId, currentSchoolId, request);
        
        log.info("Attendance updated successfully: {}", attendanceId);
        return ResponseEntity.ok(response);
    }

    // ==================== ATTENDANCE RETRIEVAL ====================

    @GetMapping("/{attendanceId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get attendance by ID", description = "Retrieve attendance record by ID.")
    public ResponseEntity<AttendanceResponse> getAttendance(
            @Parameter(description = "Attendance ID") @PathVariable String attendanceId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceResponse response = attendanceService.getAttendanceById(attendanceId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}/date/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get student attendance by date", description = "Get attendance record for a specific student and date.")
    public ResponseEntity<AttendanceResponse> getStudentAttendanceByDate(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Parameter(description = "Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceResponse response = attendanceService.getStudentAttendanceByDate(studentId, date, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get student attendance", description = "Get attendance records for a student within date range.")
    public ResponseEntity<List<AttendanceResponse>> getStudentAttendance(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<AttendanceResponse> response = attendanceService.getStudentAttendance(studentId, currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}/date/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get class attendance by date", description = "Get attendance overview for a class on a specific date.")
    public ResponseEntity<ClassAttendanceOverviewResponse> getClassAttendanceByDate(
            @Parameter(description = "Class ID") @PathVariable String classId,
            @Parameter(description = "Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        ClassAttendanceOverviewResponse response = attendanceService.getClassAttendanceByDate(classId, currentSchoolId, date);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}/today")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get today's class attendance", description = "Get today's attendance overview for a class.")
    public ResponseEntity<ClassAttendanceOverviewResponse> getTodayClassAttendance(
            @Parameter(description = "Class ID") @PathVariable String classId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        ClassAttendanceOverviewResponse response = attendanceService.getTodayClassAttendance(classId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    // ==================== ATTENDANCE LISTING & FILTERING ====================

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get attendances with filters", description = "Get paginated list of attendance records with filters.")
    public ResponseEntity<AttendanceListResponse> getAttendances(
            @Parameter(description = "School ID") @RequestParam(required = false) String schoolId,
            @Parameter(description = "Student ID") @RequestParam(required = false) String studentId,
            @Parameter(description = "Class ID") @RequestParam(required = false) String classId,
            @Parameter(description = "Section ID") @RequestParam(required = false) String sectionId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Attendance Date (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate attendanceDate,
            @Parameter(description = "Status") @RequestParam(required = false) String status,
            @Parameter(description = "Marked By") @RequestParam(required = false) String markedBy,
            @Parameter(description = "Report Type") @RequestParam(required = false) String reportType,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "attendanceDate") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "DESC") String sortDirection) {
        
        String currentSchoolId = schoolId != null ? schoolId : SecurityUtil.getCurrentUserSchoolId();
        
        AttendanceFilterRequest filterRequest = AttendanceFilterRequest.builder()
                .schoolId(currentSchoolId)
                .studentId(studentId)
                .classId(classId)
                .sectionId(sectionId)
                .startDate(startDate)
                .endDate(endDate)
                .attendanceDate(attendanceDate)
                .status(status != null ? Attendance.Status.valueOf(status) : null)
                .markedBy(markedBy)
                .reportType(reportType != null ? AttendanceReportType.valueOf(reportType) : null)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        
        AttendanceListResponse response = attendanceService.getAttendances(currentSchoolId, filterRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get class attendance", description = "Get attendance records for a class within date range.")
    public ResponseEntity<List<AttendanceResponse>> getAttendancesByClass(
            @Parameter(description = "Class ID") @PathVariable String classId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<AttendanceResponse> response = attendanceService.getAttendancesByClass(classId, currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(response);
    }

    // ==================== ATTENDANCE REPORTS ====================

    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Generate attendance report", description = "Generate comprehensive attendance report with filters.")
    public ResponseEntity<AttendanceReportResponse> generateAttendanceReport(
            @Parameter(description = "School ID") @RequestParam(required = false) String schoolId,
            @Parameter(description = "Student ID") @RequestParam(required = false) String studentId,
            @Parameter(description = "Class ID") @RequestParam(required = false) String classId,
            @Parameter(description = "Section ID") @RequestParam(required = false) String sectionId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Report Type") @RequestParam(required = false) String reportType) {
        
        String currentSchoolId = schoolId != null ? schoolId : SecurityUtil.getCurrentUserSchoolId();
        
        AttendanceFilterRequest filterRequest = AttendanceFilterRequest.builder()
                .schoolId(currentSchoolId)
                .studentId(studentId)
                .classId(classId)
                .sectionId(sectionId)
                .startDate(startDate)
                .endDate(endDate)
                .reportType(reportType != null ? AttendanceReportType.valueOf(reportType) : null)
                .build();
        
        AttendanceReportResponse response = attendanceService.generateAttendanceReport(currentSchoolId, filterRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/daily/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get daily attendance report", description = "Get attendance report for a specific date.")
    public ResponseEntity<AttendanceReportResponse> getDailyAttendanceReport(
            @Parameter(description = "Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceReportResponse response = attendanceService.getDailyAttendanceReport(currentSchoolId, date);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/weekly/{startDate}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get weekly attendance report", description = "Get weekly attendance report starting from a specific date.")
    public ResponseEntity<AttendanceReportResponse> getWeeklyAttendanceReport(
            @Parameter(description = "Week Start Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceReportResponse response = attendanceService.getWeeklyAttendanceReport(currentSchoolId, startDate);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/monthly/{year}/{month}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get monthly attendance report", description = "Get monthly attendance report for a specific year and month.")
    public ResponseEntity<AttendanceReportResponse> getMonthlyAttendanceReport(
            @Parameter(description = "Year") @PathVariable int year,
            @Parameter(description = "Month (1-12)") @PathVariable int month) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceReportResponse response = attendanceService.getMonthlyAttendanceReport(currentSchoolId, year, month);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports/custom")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get custom attendance report", description = "Get custom attendance report with date range and filters.")
    public ResponseEntity<AttendanceReportResponse> getCustomAttendanceReport(
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Class ID") @RequestParam(required = false) String classId,
            @Parameter(description = "Section ID") @RequestParam(required = false) String sectionId,
            @Parameter(description = "Status") @RequestParam(required = false) String status) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        
        AttendanceFilterRequest filters = AttendanceFilterRequest.builder()
                .classId(classId)
                .sectionId(sectionId)
                .status(status != null ? Attendance.Status.valueOf(status) : null)
                .build();
        
        AttendanceReportResponse response = attendanceService.getCustomAttendanceReport(currentSchoolId, startDate, endDate, filters);
        return ResponseEntity.ok(response);
    }

    // ==================== STUDENT-WISE REPORTS ====================

    @GetMapping("/student/{studentId}/summary")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get student attendance summary", description = "Get attendance summary for a specific student.")
    public ResponseEntity<StudentAttendanceSummary> getStudentAttendanceSummary(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        StudentAttendanceSummary response = attendanceService.getStudentAttendanceSummary(studentId, currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}/summary")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get class attendance summary", description = "Get attendance summary for all students in a class.")
    public ResponseEntity<List<StudentAttendanceSummary>> getClassAttendanceSummary(
            @Parameter(description = "Class ID") @PathVariable String classId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<StudentAttendanceSummary> response = attendanceService.getClassAttendanceSummary(classId, currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(response);
    }

    // ==================== STATISTICS & ANALYTICS ====================

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get attendance statistics", description = "Get comprehensive attendance statistics.")
    public ResponseEntity<AttendanceReportSummary> getAttendanceStatistics(
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceReportSummary response = attendanceService.getAttendanceStatistics(currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}/statistics")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get class attendance statistics", description = "Get attendance statistics for a specific class.")
    public ResponseEntity<AttendanceReportSummary> getClassAttendanceStatistics(
            @Parameter(description = "Class ID") @PathVariable String classId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        AttendanceReportSummary response = attendanceService.getClassAttendanceStatistics(classId, currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trends/daily")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get daily attendance trends", description = "Get daily attendance trends over a date range.")
    public ResponseEntity<List<DailyAttendanceSummary>> getDailyAttendanceTrends(
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<DailyAttendanceSummary> response = attendanceService.getDailyAttendanceTrends(currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(response);
    }

    // ==================== LOW ATTENDANCE ANALYSIS ====================

    @GetMapping("/low-attendance")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get low attendance students", description = "Get students with attendance below threshold.")
    public ResponseEntity<List<StudentAttendanceSummary>> getLowAttendanceStudents(
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Threshold percentage (0-100)") @RequestParam(defaultValue = "75.0") double threshold) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<StudentAttendanceSummary> response = attendanceService.getLowAttendanceStudents(currentSchoolId, startDate, endDate, threshold);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/absent/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get absent students", description = "Get all students who were absent on a specific date.")
    public ResponseEntity<List<StudentAttendanceSummary>> getAbsentStudents(
            @Parameter(description = "Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<StudentAttendanceSummary> response = attendanceService.getAbsentStudents(currentSchoolId, date);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}/without-attendance/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students without attendance", description = "Get students in a class who don't have attendance marked for a date.")
    public ResponseEntity<List<String>> getStudentsWithoutAttendance(
            @Parameter(description = "Class ID") @PathVariable String classId,
            @Parameter(description = "Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        List<String> response = attendanceService.getStudentsWithoutAttendance(classId, date);
        return ResponseEntity.ok(response);
    }

    // ==================== RECENT ATTENDANCE ====================

    @GetMapping("/student/{studentId}/recent")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get recent attendance", description = "Get recent attendance records for a student.")
    public ResponseEntity<List<RecentAttendanceItem>> getRecentAttendance(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Parameter(description = "Number of days") @RequestParam(defaultValue = "7") int days) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<RecentAttendanceItem> response = attendanceService.getRecentAttendance(studentId, currentSchoolId, days);
        
        return ResponseEntity.ok(response);
    }

    // ==================== UTILITY METHODS ====================

    @GetMapping("/student/{studentId}/percentage")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Calculate attendance percentage", description = "Calculate attendance percentage for a student.")
    public ResponseEntity<Double> calculateAttendancePercentage(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Parameter(description = "Start Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        double percentage = attendanceService.calculateAttendancePercentage(studentId, currentSchoolId, startDate, endDate);
        
        return ResponseEntity.ok(percentage);
    }

    @GetMapping("/validate/{studentId}/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Check if attendance is marked", description = "Check if attendance is already marked for a student on a date.")
    public ResponseEntity<Boolean> isAttendanceMarked(
            @Parameter(description = "Student ID") @PathVariable String studentId,
            @Parameter(description = "Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        boolean isMarked = attendanceService.isAttendanceMarked(studentId, date);
        return ResponseEntity.ok(isMarked);
    }

    // ==================== DELETE OPERATIONS ====================

    @DeleteMapping("/{attendanceId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Delete attendance", description = "Delete an attendance record. Only SCHOOL_ADMIN can perform this operation.")
    public ResponseEntity<Void> deleteAttendance(
            @Parameter(description = "Attendance ID") @PathVariable String attendanceId) {
        
        log.info("Deleting attendance: {}", attendanceId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        attendanceService.deleteAttendance(attendanceId, currentSchoolId);
        
        log.info("Attendance deleted successfully: {}", attendanceId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/class/{classId}/date/{date}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Delete bulk attendance", description = "Delete all attendance records for a class on a specific date.")
    public ResponseEntity<Void> deleteBulkAttendance(
            @Parameter(description = "Class ID") @PathVariable String classId,
            @Parameter(description = "Date (YYYY-MM-DD)") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        log.info("Deleting bulk attendance for class: {} on date: {}", classId, date);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        attendanceService.deleteBulkAttendance(classId, currentSchoolId, date);
        
        log.info("Bulk attendance deleted successfully for class: {} on date: {}", classId, date);
        return ResponseEntity.noContent().build();
    }
}
