package com.laitusneo.eschool.dto.student;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.laitusneo.eschool.entity.Attendance;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AttendanceDtos {

    // ==================== REQUEST DTOs ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AttendanceMarkRequest {

        @NotBlank(message = "Student ID is required")
        private String studentId;

        @NotBlank(message = "Class ID is required")
        private String classId;

        @NotNull(message = "Attendance date is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate attendanceDate;

        @NotNull(message = "Attendance status is required")
        private Attendance.Status status;

        private String notes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkAttendanceMarkRequest {

        @NotBlank(message = "Class ID is required")
        private String classId;

        @NotNull(message = "Attendance date is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate attendanceDate;

        @NotEmpty(message = "Student attendance list cannot be empty")
        private List<StudentAttendanceItem> studentAttendances;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        public static class StudentAttendanceItem {

            @NotBlank(message = "Student ID is required")
            private String studentId;

            @NotNull(message = "Attendance status is required")
            private Attendance.Status status;

            private String notes;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AttendanceUpdateRequest {

        @NotNull(message = "Attendance status is required")
        private Attendance.Status status;

        private String notes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AttendanceFilterRequest {

        private String schoolId;
        private String studentId;
        private String classId;
        private String sectionId;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate startDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate endDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate attendanceDate;

        private Attendance.Status status;
        private String markedBy;

        // Report Type
        private AttendanceReportType reportType;

        // Pagination
        @Min(value = 0, message = "Page number must be non-negative")
        @Builder.Default
        private Integer page = 0;

        @Min(value = 1, message = "Page size must be at least 1")
        @Max(value = 100, message = "Page size must not exceed 100")
        @Builder.Default
        private Integer size = 20;

        // Sorting
        @Builder.Default
        private String sortBy = "attendanceDate";
        @Builder.Default
        private String sortDirection = "DESC";
    }

    public enum AttendanceReportType {
        DAILY, WEEKLY, MONTHLY, CUSTOM_RANGE, STUDENT_WISE, CLASS_WISE
    }

    // ==================== RESPONSE DTOs ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AttendanceResponse {

        private String attendanceId;
        private String schoolId;
        private String studentId;
        private String classId;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate attendanceDate;

        private Attendance.Status status;
        private String markedBy;
        private String markedByName;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime markedAt;

        private String notes;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updatedAt;

        // Student Information (for reports)
        private String studentName;
        private String studentCode;
        private String rollNumber;

        // Class Information
        private String className;
        private String sectionName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentAttendanceResponse {

        private String studentId;
        private String studentName;
        private String studentCode;
        private String rollNumber;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate attendanceDate;

        private Attendance.Status status;
        private String notes;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime markedAt;

        private String markedBy;
        private String markedByName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AttendanceListResponse {

        private List<AttendanceResponse> attendances;
        private Integer totalElements;
        private Integer totalPages;
        private Integer currentPage;
        private Integer pageSize;
        private Boolean hasNext;
        private Boolean hasPrevious;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AttendanceReportResponse {

        private String reportType;
        private String reportTitle;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime generatedAt;

        private String generatedBy;
        private AttendanceFilterRequest filters;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate startDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate endDate;

        private List<AttendanceResponse> attendances;
        private AttendanceReportSummary summary;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AttendanceReportSummary {

        private Integer totalDays;
        private Integer totalStudents;
        private Integer totalPresentDays;
        private Integer totalAbsentDays;
        private Integer totalLateDays;
        private Integer totalHalfDays;
        private Integer totalExcusedDays;

        private Double overallAttendancePercentage;
        private Double averageAttendancePercentage;

        // Daily breakdown (for weekly/monthly reports)
        private Map<LocalDate, DailyAttendanceSummary> dailyBreakdown;

        // Student-wise breakdown (for class reports)
        private List<StudentAttendanceSummary> studentBreakdown;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DailyAttendanceSummary {

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate date;

        private Integer totalStudents;
        private Integer presentCount;
        private Integer absentCount;
        private Integer lateCount;
        private Integer halfDayCount;
        private Integer excusedCount;
        private Double attendancePercentage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentAttendanceSummary {

        private String studentId;
        private String studentName;
        private String studentCode;
        private String rollNumber;

        private Integer totalDays;
        private Integer presentDays;
        private Integer absentDays;
        private Integer lateDays;
        private Integer halfDays;
        private Integer excusedDays;

        private Double attendancePercentage;
        private String attendanceGrade; // Excellent, Good, Average, Poor

        // Recent attendance pattern (last 7 days)
        private List<RecentAttendanceItem> recentAttendance;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class RecentAttendanceItem {

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate date;

        private Attendance.Status status;
        private String notes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ClassAttendanceOverviewResponse {

        private String classId;
        private String className;
        private String sectionName;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate attendanceDate;

        private Integer totalStudents;
        private Integer markedStudents;
        private Integer presentStudents;
        private Integer absentStudents;
        private Integer lateStudents;
        private Integer halfDayStudents;
        private Integer excusedStudents;

        private Double attendancePercentage;
        private Boolean isCompleted; // All students marked

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime lastUpdated;

        private List<StudentAttendanceResponse> studentAttendances;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkAttendanceResponse {

        private String classId;
        private String className;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate attendanceDate;

        private Integer totalStudents;
        private Integer successfullyMarked;
        private Integer failed;

        private List<String> errors;
        private List<AttendanceResponse> markedAttendances;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime processedAt;
    }
}
