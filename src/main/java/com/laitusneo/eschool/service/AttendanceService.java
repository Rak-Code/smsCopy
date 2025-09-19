package com.laitusneo.eschool.service;

import com.laitusneo.eschool.dto.student.AttendanceDtos.*;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    // Attendance Marking
    AttendanceResponse markAttendance(AttendanceMarkRequest request, String markedBy, String schoolId);
    
    BulkAttendanceResponse markBulkAttendance(BulkAttendanceMarkRequest request, String markedBy, String schoolId);
    
    AttendanceResponse updateAttendance(String attendanceId, String schoolId, AttendanceUpdateRequest request);

    // Attendance Retrieval
    AttendanceResponse getAttendanceById(String attendanceId, String schoolId);
    
    AttendanceResponse getStudentAttendanceByDate(String studentId, LocalDate attendanceDate, String schoolId);
    
    List<AttendanceResponse> getStudentAttendance(String studentId, String schoolId, LocalDate startDate, LocalDate endDate);
    
    ClassAttendanceOverviewResponse getClassAttendanceByDate(String classId, String schoolId, LocalDate attendanceDate);

    // Attendance Listing and Filtering
    AttendanceListResponse getAttendances(String schoolId, AttendanceFilterRequest filterRequest);
    
    List<AttendanceResponse> getAttendancesByClass(String classId, String schoolId, LocalDate startDate, LocalDate endDate);
    
    List<AttendanceResponse> getAttendancesByStudent(String studentId, String schoolId, LocalDate startDate, LocalDate endDate);

    // Attendance Reports
    AttendanceReportResponse generateAttendanceReport(String schoolId, AttendanceFilterRequest filterRequest);
    
    AttendanceReportResponse getDailyAttendanceReport(String schoolId, LocalDate date);
    
    AttendanceReportResponse getWeeklyAttendanceReport(String schoolId, LocalDate startDate);
    
    AttendanceReportResponse getMonthlyAttendanceReport(String schoolId, int year, int month);
    
    AttendanceReportResponse getCustomAttendanceReport(String schoolId, LocalDate startDate, LocalDate endDate, AttendanceFilterRequest filters);

    // Student-wise Reports
    StudentAttendanceSummary getStudentAttendanceSummary(String studentId, String schoolId, LocalDate startDate, LocalDate endDate);
    
    List<StudentAttendanceSummary> getClassAttendanceSummary(String classId, String schoolId, LocalDate startDate, LocalDate endDate);
    
    List<StudentAttendanceSummary> getMultipleStudentsAttendanceSummary(List<String> studentIds, String schoolId, LocalDate startDate, LocalDate endDate);

    // Attendance Statistics
    AttendanceReportSummary getAttendanceStatistics(String schoolId, LocalDate startDate, LocalDate endDate);
    
    AttendanceReportSummary getClassAttendanceStatistics(String classId, String schoolId, LocalDate startDate, LocalDate endDate);
    
    List<DailyAttendanceSummary> getDailyAttendanceTrends(String schoolId, LocalDate startDate, LocalDate endDate);

    // Low Attendance Analysis
    List<StudentAttendanceSummary> getLowAttendanceStudents(String schoolId, LocalDate startDate, LocalDate endDate, double threshold);
    
    List<StudentAttendanceSummary> getAbsentStudents(String schoolId, LocalDate date);
    
    List<String> getStudentsWithoutAttendance(String classId, LocalDate date);

    // Bulk Operations
    List<AttendanceResponse> bulkUpdateAttendance(String schoolId, List<AttendanceUpdateRequest> requests);
    
    void deleteAttendance(String attendanceId, String schoolId);
    
    void deleteBulkAttendance(String classId, String schoolId, LocalDate date);

    // Validation and Utility
    boolean isAttendanceMarked(String studentId, LocalDate date);
    
    boolean canMarkAttendance(String studentId, String classId, LocalDate date);
    
    List<String> validateBulkAttendanceRequest(BulkAttendanceMarkRequest request);

    // Recent Attendance
    List<RecentAttendanceItem> getRecentAttendance(String studentId, String schoolId, int days);
    
    ClassAttendanceOverviewResponse getTodayClassAttendance(String classId, String schoolId);

    // Attendance Percentage Calculations
    double calculateAttendancePercentage(String studentId, String schoolId, LocalDate startDate, LocalDate endDate);
    
    String getAttendanceGrade(double attendancePercentage);
    
    List<Object[]> getMonthlyAttendanceTrends(String schoolId, int year);
}
