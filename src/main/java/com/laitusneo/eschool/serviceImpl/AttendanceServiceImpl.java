package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.dto.student.AttendanceDtos.*;
import com.laitusneo.eschool.entity.Attendance;
import com.laitusneo.eschool.entity.ClassEnrollment;
import com.laitusneo.eschool.entity.Student;
import com.laitusneo.eschool.entity.User;
import com.laitusneo.eschool.repository.AttendanceRepository;
import com.laitusneo.eschool.repository.ClassEnrollmentRepository;
import com.laitusneo.eschool.repository.StudentRepository;
import com.laitusneo.eschool.repository.UserRepository;
import com.laitusneo.eschool.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final ClassEnrollmentRepository classEnrollmentRepository;
    private final UserRepository userRepository;

    // ==================== ATTENDANCE MARKING ====================

    
    @Override
    public AttendanceResponse markAttendance(AttendanceMarkRequest request, String markedBy, String schoolId) {
        log.info("Marking attendance for student: {} on date: {}", request.getStudentId(), request.getAttendanceDate());

        // Validate student exists and belongs to school
        studentRepository.findByStudentIdAndSchoolId(request.getStudentId(), schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found or doesn't belong to school"));

        // Check if attendance already marked
        if (attendanceRepository.existsByStudentIdAndAttendanceDateAndSchoolId(
                request.getStudentId(), request.getAttendanceDate(), schoolId)) {
            throw new IllegalArgumentException("Attendance already marked for this student on this date");
        }

        // Validate class enrollment - we'll use a different approach since we need current academic year
        // For now, we'll assume the student is enrolled if they exist in the school
        // In a real implementation, you'd need to get the current academic year

        // Create attendance record
        Attendance attendance = Attendance.builder()
                .schoolId(schoolId)
                .studentId(request.getStudentId())
                .classId(request.getClassId())
                .attendanceDate(request.getAttendanceDate())
                .status(request.getStatus())
                .markedBy(markedBy)
                .notes(request.getNotes())
                .build();

        attendance = attendanceRepository.save(attendance);
        log.info("Attendance marked successfully with ID: {}", attendance.getAttendanceId());

        return convertToResponse(attendance);
    }

    @Override
    public BulkAttendanceResponse markBulkAttendance(BulkAttendanceMarkRequest request, String markedBy, String schoolId) {
        log.info("Marking bulk attendance for class: {} on date: {}", request.getClassId(), request.getAttendanceDate());

        List<AttendanceResponse> markedAttendances = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int successfullyMarked = 0;
        int failed = 0;

        for (BulkAttendanceMarkRequest.StudentAttendanceItem item : request.getStudentAttendances()) {
            try {
                AttendanceMarkRequest markRequest = AttendanceMarkRequest.builder()
                        .studentId(item.getStudentId())
                        .classId(request.getClassId())
                        .attendanceDate(request.getAttendanceDate())
                        .status(item.getStatus())
                        .notes(item.getNotes())
                        .build();

                AttendanceResponse response = markAttendance(markRequest, markedBy, schoolId);
                markedAttendances.add(response);
                successfullyMarked++;
            } catch (Exception e) {
                errors.add("Student " + item.getStudentId() + ": " + e.getMessage());
                failed++;
            }
        }

        return BulkAttendanceResponse.builder()
                .classId(request.getClassId())
                .attendanceDate(request.getAttendanceDate())
                .totalStudents(request.getStudentAttendances().size())
                .successfullyMarked(successfullyMarked)
                .failed(failed)
                .errors(errors)
                .markedAttendances(markedAttendances)
                .processedAt(LocalDateTime.now())
                .build();
    }

    @Override
    public AttendanceResponse updateAttendance(String attendanceId, String schoolId, AttendanceUpdateRequest request) {
        log.info("Updating attendance: {}", attendanceId);

        Attendance attendance = attendanceRepository.findByAttendanceIdAndSchoolId(attendanceId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Attendance record not found"));

        attendance.setStatus(request.getStatus());
        attendance.setNotes(request.getNotes());
        attendance.setUpdatedAt(LocalDateTime.now());

        attendance = attendanceRepository.save(attendance);
        log.info("Attendance updated successfully: {}", attendanceId);

        return convertToResponse(attendance);
    }

    // ==================== ATTENDANCE RETRIEVAL ====================

    @Override
    public AttendanceResponse getAttendanceById(String attendanceId, String schoolId) {
        Attendance attendance = attendanceRepository.findByAttendanceIdAndSchoolId(attendanceId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Attendance record not found"));

        return convertToResponse(attendance);
    }

    @Override
    public AttendanceResponse getStudentAttendanceByDate(String studentId, LocalDate attendanceDate, String schoolId) {
        Attendance attendance = attendanceRepository.findByStudentIdAndAttendanceDateAndSchoolId(studentId, attendanceDate, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Attendance record not found for the specified date"));

        return convertToResponse(attendance);
    }

    @Override
    public List<AttendanceResponse> getStudentAttendance(String studentId, String schoolId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendances = attendanceRepository.findByStudentIdAndSchoolIdAndAttendanceDateBetween(
                studentId, schoolId, startDate, endDate);

        return attendances.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ClassAttendanceOverviewResponse getClassAttendanceByDate(String classId, String schoolId, LocalDate attendanceDate) {
        List<Attendance> attendances = attendanceRepository.findByClassIdAndSchoolIdAndAttendanceDate(classId, schoolId, attendanceDate);
        
        // Get all enrolled students for the class - using current academic year
        // For now, we'll get all enrollments for the class and filter by status
        List<ClassEnrollment> allEnrollments = classEnrollmentRepository.findByClassIdAndSchoolIdAndStatus(classId, schoolId, ClassEnrollment.Status.ENROLLED);
        List<ClassEnrollment> enrollments = allEnrollments; // In a real implementation, filter by current academic year
        
        int totalStudents = enrollments.size();
        int markedStudents = attendances.size();
        int presentStudents = (int) attendances.stream().filter(Attendance::isPresent).count();
        int absentStudents = (int) attendances.stream().filter(Attendance::isAbsent).count();
        int lateStudents = (int) attendances.stream().filter(Attendance::isLate).count();
        int halfDayStudents = (int) attendances.stream().filter(Attendance::isHalfDay).count();
        int excusedStudents = (int) attendances.stream().filter(Attendance::isExcused).count();
        
        double attendancePercentage = totalStudents > 0 ? (double) presentStudents / totalStudents * 100 : 0.0;
        boolean isCompleted = markedStudents == totalStudents;
        
        LocalDateTime lastUpdated = attendances.stream()
                .map(Attendance::getUpdatedAt)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        List<StudentAttendanceResponse> studentAttendances = attendances.stream()
                .map(this::convertToStudentAttendanceResponse)
                .collect(Collectors.toList());

        return ClassAttendanceOverviewResponse.builder()
                .classId(classId)
                .attendanceDate(attendanceDate)
                .totalStudents(totalStudents)
                .markedStudents(markedStudents)
                .presentStudents(presentStudents)
                .absentStudents(absentStudents)
                .lateStudents(lateStudents)
                .halfDayStudents(halfDayStudents)
                .excusedStudents(excusedStudents)
                .attendancePercentage(attendancePercentage)
                .isCompleted(isCompleted)
                .lastUpdated(lastUpdated)
                .studentAttendances(studentAttendances)
                .build();
    }

    @Override
    public ClassAttendanceOverviewResponse getTodayClassAttendance(String classId, String schoolId) {
        return getClassAttendanceByDate(classId, schoolId, LocalDate.now());
    }

    // ==================== ATTENDANCE LISTING & FILTERING ====================

    @Override
    public AttendanceListResponse getAttendances(String schoolId, AttendanceFilterRequest filterRequest) {
        Sort sort = Sort.by(Sort.Direction.fromString(filterRequest.getSortDirection()), filterRequest.getSortBy());
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getSize(), sort);

        Page<Attendance> attendancePage;

        if (filterRequest.getStudentId() != null) {
            if (filterRequest.getStartDate() != null && filterRequest.getEndDate() != null) {
                attendancePage = attendanceRepository.findByStudentIdAndSchoolIdAndAttendanceDateBetween(
                        filterRequest.getStudentId(), schoolId, filterRequest.getStartDate(), filterRequest.getEndDate(), pageable);
            } else {
                attendancePage = attendanceRepository.findByStudentIdAndSchoolId(filterRequest.getStudentId(), schoolId, pageable);
            }
        } else if (filterRequest.getClassId() != null) {
            if (filterRequest.getStartDate() != null && filterRequest.getEndDate() != null) {
                attendancePage = attendanceRepository.findByClassIdAndSchoolIdAndAttendanceDateBetween(
                        filterRequest.getClassId(), schoolId, filterRequest.getStartDate(), filterRequest.getEndDate(), pageable);
            } else {
                attendancePage = attendanceRepository.findByClassIdAndSchoolIdAndAttendanceDateBetween(
                        filterRequest.getClassId(), schoolId, LocalDate.now().minusMonths(1), LocalDate.now(), pageable);
            }
        } else {
            if (filterRequest.getStartDate() != null && filterRequest.getEndDate() != null) {
                attendancePage = attendanceRepository.findBySchoolIdAndAttendanceDateBetween(
                        schoolId, filterRequest.getStartDate(), filterRequest.getEndDate(), pageable);
            } else {
                attendancePage = attendanceRepository.findBySchoolIdAndAttendanceDateBetween(
                        schoolId, LocalDate.now().minusMonths(1), LocalDate.now(), pageable);
            }
        }

        List<AttendanceResponse> attendances = attendancePage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return AttendanceListResponse.builder()
                .attendances(attendances)
                .totalElements((int) attendancePage.getTotalElements())
                .totalPages(attendancePage.getTotalPages())
                .currentPage(attendancePage.getNumber())
                .pageSize(attendancePage.getSize())
                .hasNext(attendancePage.hasNext())
                .hasPrevious(attendancePage.hasPrevious())
                .build();
    }

    @Override
    public List<AttendanceResponse> getAttendancesByClass(String classId, String schoolId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendances = attendanceRepository.findByClassIdAndSchoolIdAndAttendanceDateBetween(
                classId, schoolId, startDate, endDate);

        return attendances.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceResponse> getAttendancesByStudent(String studentId, String schoolId, LocalDate startDate, LocalDate endDate) {
        return getStudentAttendance(studentId, schoolId, startDate, endDate);
    }

    // ==================== ATTENDANCE REPORTS ====================

    @Override
    public AttendanceReportResponse generateAttendanceReport(String schoolId, AttendanceFilterRequest filterRequest) {
        LocalDate startDate = filterRequest.getStartDate() != null ? filterRequest.getStartDate() : LocalDate.now().minusMonths(1);
        LocalDate endDate = filterRequest.getEndDate() != null ? filterRequest.getEndDate() : LocalDate.now();

        List<Attendance> attendances;
        if (filterRequest.getStudentId() != null) {
            attendances = attendanceRepository.findByStudentIdAndSchoolIdAndAttendanceDateBetween(
                    filterRequest.getStudentId(), schoolId, startDate, endDate);
        } else if (filterRequest.getClassId() != null) {
            attendances = attendanceRepository.findByClassIdAndSchoolIdAndAttendanceDateBetween(
                    filterRequest.getClassId(), schoolId, startDate, endDate);
        } else {
            attendances = attendanceRepository.findBySchoolIdAndAttendanceDateBetween(schoolId, startDate, endDate);
        }

        AttendanceReportSummary summary = calculateReportSummary(attendances, startDate, endDate);
        List<AttendanceResponse> attendanceResponses = attendances.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return AttendanceReportResponse.builder()
                .reportType(filterRequest.getReportType() != null ? filterRequest.getReportType().name() : "CUSTOM")
                .reportTitle("Attendance Report")
                .generatedAt(LocalDateTime.now())
                .filters(filterRequest)
                .startDate(startDate)
                .endDate(endDate)
                .attendances(attendanceResponses)
                .summary(summary)
                .build();
    }

    @Override
    public AttendanceReportResponse getDailyAttendanceReport(String schoolId, LocalDate date) {
        AttendanceFilterRequest filterRequest = AttendanceFilterRequest.builder()
                .attendanceDate(date)
                .reportType(AttendanceReportType.DAILY)
                .build();

        return generateAttendanceReport(schoolId, filterRequest);
    }

    @Override
    public AttendanceReportResponse getWeeklyAttendanceReport(String schoolId, LocalDate startDate) {
        LocalDate endDate = startDate.plusDays(6);
        
        AttendanceFilterRequest filterRequest = AttendanceFilterRequest.builder()
                .startDate(startDate)
                .endDate(endDate)
                .reportType(AttendanceReportType.WEEKLY)
                .build();

        return generateAttendanceReport(schoolId, filterRequest);
    }

    @Override
    public AttendanceReportResponse getMonthlyAttendanceReport(String schoolId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        
        AttendanceFilterRequest filterRequest = AttendanceFilterRequest.builder()
                .startDate(startDate)
                .endDate(endDate)
                .reportType(AttendanceReportType.MONTHLY)
                .build();

        return generateAttendanceReport(schoolId, filterRequest);
    }

    @Override
    public AttendanceReportResponse getCustomAttendanceReport(String schoolId, LocalDate startDate, LocalDate endDate, AttendanceFilterRequest filters) {
        AttendanceFilterRequest filterRequest = AttendanceFilterRequest.builder()
                .startDate(startDate)
                .endDate(endDate)
                .reportType(AttendanceReportType.CUSTOM_RANGE)
                .classId(filters.getClassId())
                .sectionId(filters.getSectionId())
                .status(filters.getStatus())
                .build();

        return generateAttendanceReport(schoolId, filterRequest);
    }

    // ==================== STUDENT-WISE REPORTS ====================

    @Override
    public StudentAttendanceSummary getStudentAttendanceSummary(String studentId, String schoolId, LocalDate startDate, LocalDate endDate) {
        Object[] summaryData = attendanceRepository.getStudentAttendanceSummary(studentId, schoolId, startDate, endDate);
        
        if (summaryData == null || summaryData.length == 0) {
            return StudentAttendanceSummary.builder()
                    .studentId(studentId)
                    .totalDays(0)
                    .presentDays(0)
                    .absentDays(0)
                    .lateDays(0)
                    .halfDays(0)
                    .excusedDays(0)
                    .attendancePercentage(0.0)
                    .attendanceGrade("N/A")
                    .build();
        }

        Long totalDays = (Long) summaryData[0];
        Long presentDays = (Long) summaryData[1];
        Long absentDays = (Long) summaryData[2];
        Long lateDays = (Long) summaryData[3];
        Long halfDays = (Long) summaryData[4];
        Long excusedDays = (Long) summaryData[5];

        double attendancePercentage = totalDays > 0 ? (double) presentDays / totalDays * 100 : 0.0;
        String attendanceGrade = getAttendanceGrade(attendancePercentage);

        // Get student details
        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId).orElse(null);
        String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Unknown";
        String studentCode = student != null ? student.getStudentCode() : "";

        // Get recent attendance
        List<RecentAttendanceItem> recentAttendance = getRecentAttendance(studentId, schoolId, 7);

        return StudentAttendanceSummary.builder()
                .studentId(studentId)
                .studentName(studentName)
                .studentCode(studentCode)
                .totalDays(totalDays.intValue())
                .presentDays(presentDays.intValue())
                .absentDays(absentDays.intValue())
                .lateDays(lateDays.intValue())
                .halfDays(halfDays.intValue())
                .excusedDays(excusedDays.intValue())
                .attendancePercentage(attendancePercentage)
                .attendanceGrade(attendanceGrade)
                .recentAttendance(recentAttendance)
                .build();
    }

    @Override
    public List<StudentAttendanceSummary> getClassAttendanceSummary(String classId, String schoolId, LocalDate startDate, LocalDate endDate) {
        // Get all enrolled students in the class - using current academic year
        List<ClassEnrollment> enrollments = classEnrollmentRepository.findByClassIdAndSchoolIdAndStatus(classId, schoolId, ClassEnrollment.Status.ENROLLED);
        List<String> studentIds = enrollments.stream()
                .map(ClassEnrollment::getStudentId)
                .collect(Collectors.toList());

        return getMultipleStudentsAttendanceSummary(studentIds, schoolId, startDate, endDate);
    }

    @Override
    public List<StudentAttendanceSummary> getMultipleStudentsAttendanceSummary(List<String> studentIds, String schoolId, LocalDate startDate, LocalDate endDate) {
        List<Object[]> summaryData = attendanceRepository.getMultipleStudentsAttendanceSummary(studentIds, schoolId, startDate, endDate);
        
        Map<String, StudentAttendanceSummary> summaryMap = new HashMap<>();
        
        // Process summary data
        for (Object[] data : summaryData) {
            String studentId = (String) data[0];
            Long totalDays = (Long) data[1];
            Long presentDays = (Long) data[2];
            Long absentDays = (Long) data[3];
            
            double attendancePercentage = totalDays > 0 ? (double) presentDays / totalDays * 100 : 0.0;
            String attendanceGrade = getAttendanceGrade(attendancePercentage);
            
            // Get student details
            Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId).orElse(null);
            String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Unknown";
            String studentCode = student != null ? student.getStudentCode() : "";
            
            summaryMap.put(studentId, StudentAttendanceSummary.builder()
                    .studentId(studentId)
                    .studentName(studentName)
                    .studentCode(studentCode)
                    .totalDays(totalDays.intValue())
                    .presentDays(presentDays.intValue())
                    .absentDays(absentDays.intValue())
                    .attendancePercentage(attendancePercentage)
                    .attendanceGrade(attendanceGrade)
                    .build());
        }
        
        // Add students with no attendance records
        for (String studentId : studentIds) {
            if (!summaryMap.containsKey(studentId)) {
                Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId).orElse(null);
                String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Unknown";
                String studentCode = student != null ? student.getStudentCode() : "";
                
                summaryMap.put(studentId, StudentAttendanceSummary.builder()
                        .studentId(studentId)
                        .studentName(studentName)
                        .studentCode(studentCode)
                        .totalDays(0)
                        .presentDays(0)
                        .absentDays(0)
                        .attendancePercentage(0.0)
                        .attendanceGrade("N/A")
                        .build());
            }
        }
        
        return new ArrayList<>(summaryMap.values());
    }

    // ==================== ATTENDANCE STATISTICS ====================

    @Override
    public AttendanceReportSummary getAttendanceStatistics(String schoolId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendances = attendanceRepository.findBySchoolIdAndAttendanceDateBetween(schoolId, startDate, endDate);
        return calculateReportSummary(attendances, startDate, endDate);
    }

    @Override
    public AttendanceReportSummary getClassAttendanceStatistics(String classId, String schoolId, LocalDate startDate, LocalDate endDate) {
        List<Attendance> attendances = attendanceRepository.findByClassIdAndSchoolIdAndAttendanceDateBetween(classId, schoolId, startDate, endDate);
        return calculateReportSummary(attendances, startDate, endDate);
    }

    @Override
    public List<DailyAttendanceSummary> getDailyAttendanceTrends(String schoolId, LocalDate startDate, LocalDate endDate) {
        List<Object[]> trendsData = attendanceRepository.getSchoolAttendanceTrends(schoolId, startDate, endDate);
        
        return trendsData.stream()
                .map(data -> {
                    LocalDate date = (LocalDate) data[0];
                    Long total = (Long) data[1];
                    Long present = (Long) data[2];
                    double percentage = total > 0 ? (double) present / total * 100 : 0.0;
                    
                    return DailyAttendanceSummary.builder()
                            .date(date)
                            .totalStudents(total.intValue())
                            .presentCount(present.intValue())
                            .absentCount(total.intValue() - present.intValue())
                            .attendancePercentage(percentage)
                            .build();
                })
                .collect(Collectors.toList());
    }

    // ==================== LOW ATTENDANCE ANALYSIS ====================

    @Override
    public List<StudentAttendanceSummary> getLowAttendanceStudents(String schoolId, LocalDate startDate, LocalDate endDate, double threshold) {
        List<Object[]> lowAttendanceData = attendanceRepository.findLowAttendanceStudents(schoolId, startDate, endDate, threshold);
        
        return lowAttendanceData.stream()
                .map(data -> {
                    String studentId = (String) data[0];
                    Long totalDays = (Long) data[1];
                    Long presentDays = (Long) data[2];
                    Double attendancePercentage = (Double) data[3];
                    
                    Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId).orElse(null);
                    String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Unknown";
                    String studentCode = student != null ? student.getStudentCode() : "";
                    
                    return StudentAttendanceSummary.builder()
                            .studentId(studentId)
                            .studentName(studentName)
                            .studentCode(studentCode)
                            .totalDays(totalDays.intValue())
                            .presentDays(presentDays.intValue())
                            .absentDays(totalDays.intValue() - presentDays.intValue())
                            .attendancePercentage(attendancePercentage)
                            .attendanceGrade(getAttendanceGrade(attendancePercentage))
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentAttendanceSummary> getAbsentStudents(String schoolId, LocalDate date) {
        List<Attendance> allAttendances = attendanceRepository.findBySchoolIdAndAttendanceDate(schoolId, date);
        List<Attendance> absentAttendances = allAttendances.stream()
                .filter(attendance -> attendance.getStatus() == Attendance.Status.ABSENT)
                .collect(Collectors.toList());
        
        return absentAttendances.stream()
                .map(attendance -> {
                    Student student = studentRepository.findByStudentIdAndSchoolId(attendance.getStudentId(), schoolId).orElse(null);
                    String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Unknown";
                    String studentCode = student != null ? student.getStudentCode() : "";
                    
                    return StudentAttendanceSummary.builder()
                            .studentId(attendance.getStudentId())
                            .studentName(studentName)
                            .studentCode(studentCode)
                            .totalDays(1)
                            .presentDays(0)
                            .absentDays(1)
                            .attendancePercentage(0.0)
                            .attendanceGrade("Poor")
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getStudentsWithoutAttendance(String classId, LocalDate date) {
        return attendanceRepository.findStudentsWithoutAttendance(classId, date);
    }

    // ==================== BULK OPERATIONS ====================

    @Override
    public List<AttendanceResponse> bulkUpdateAttendance(String schoolId, List<AttendanceUpdateRequest> requests) {
        List<AttendanceResponse> responses = new ArrayList<>();
        
        for (AttendanceUpdateRequest request : requests) {
            try {
                // This would need attendanceId in the request, but the interface doesn't have it
                // For now, we'll skip this implementation
                log.warn("Bulk update attendance not fully implemented - missing attendanceId in request for status: {}", 
                        request.getStatus() != null ? request.getStatus().name() : "null");
            } catch (Exception e) {
                log.error("Error updating attendance: {}", e.getMessage());
            }
        }
        
        return responses;
    }

    @Override
    public void deleteAttendance(String attendanceId, String schoolId) {
        Attendance attendance = attendanceRepository.findByAttendanceIdAndSchoolId(attendanceId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Attendance record not found"));
        
        attendanceRepository.delete(attendance);
        log.info("Attendance deleted successfully: {}", attendanceId);
    }

    @Override
    public void deleteBulkAttendance(String classId, String schoolId, LocalDate date) {
        List<String> attendanceIds = attendanceRepository.findAttendanceIdsByClassAndDate(classId, schoolId, date);
        attendanceRepository.deleteAllById(attendanceIds);
        log.info("Bulk attendance deleted successfully for class: {} on date: {}", classId, date);
    }

    // ==================== VALIDATION AND UTILITY ====================

    @Override
    public boolean isAttendanceMarked(String studentId, LocalDate date) {
        return attendanceRepository.existsByStudentIdAndAttendanceDate(studentId, date);
    }

    @Override
    public boolean canMarkAttendance(String studentId, String classId, LocalDate date) {
        // Check if student is enrolled in the class - simplified check
        // In a real implementation, you'd need to check current academic year
        boolean isEnrolled = true; // Simplified for now
        
        // Check if attendance is not already marked
        boolean notMarked = !attendanceRepository.existsByStudentIdAndAttendanceDate(studentId, date);
        
        return isEnrolled && notMarked;
    }

    @Override
    public List<String> validateBulkAttendanceRequest(BulkAttendanceMarkRequest request) {
        List<String> errors = new ArrayList<>();
        
        for (BulkAttendanceMarkRequest.StudentAttendanceItem item : request.getStudentAttendances()) {
            if (!canMarkAttendance(item.getStudentId(), request.getClassId(), request.getAttendanceDate())) {
                errors.add("Cannot mark attendance for student " + item.getStudentId());
            }
        }
        
        return errors;
    }

    @Override
    public List<RecentAttendanceItem> getRecentAttendance(String studentId, String schoolId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        
        List<Attendance> attendances = attendanceRepository.findByStudentIdAndSchoolIdAndAttendanceDateBetween(
                studentId, schoolId, startDate, endDate);
        
        return attendances.stream()
                .map(attendance -> RecentAttendanceItem.builder()
                        .date(attendance.getAttendanceDate())
                        .status(attendance.getStatus())
                        .notes(attendance.getNotes())
                        .build())
                .collect(Collectors.toList());
    }

    // ==================== ATTENDANCE PERCENTAGE CALCULATIONS ====================

    @Override
    public double calculateAttendancePercentage(String studentId, String schoolId, LocalDate startDate, LocalDate endDate) {
        Object[] summaryData = attendanceRepository.getStudentAttendanceSummary(studentId, schoolId, startDate, endDate);
        
        if (summaryData == null || summaryData.length < 2) {
            return 0.0;
        }
        
        Long totalDays = (Long) summaryData[0];
        Long presentDays = (Long) summaryData[1];
        
        return totalDays > 0 ? (double) presentDays / totalDays * 100 : 0.0;
    }

    @Override
    public String getAttendanceGrade(double attendancePercentage) {
        if (attendancePercentage >= 95) return "Excellent";
        if (attendancePercentage >= 85) return "Good";
        if (attendancePercentage >= 75) return "Average";
        if (attendancePercentage >= 60) return "Below Average";
        return "Poor";
    }

    @Override
    public List<Object[]> getMonthlyAttendanceTrends(String schoolId, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        
        return attendanceRepository.getMonthlyAttendanceSummary(schoolId, startDate, endDate);
    }

    // ==================== HELPER METHODS ====================

    private AttendanceResponse convertToResponse(Attendance attendance) {
        // Get student details
        Student student = studentRepository.findByStudentIdAndSchoolId(attendance.getStudentId(), attendance.getSchoolId()).orElse(null);
        String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Unknown";
        String studentCode = student != null ? student.getStudentCode() : "";
        
        // Get marked by user details
        User markedByUser = userRepository.findById(attendance.getMarkedBy()).orElse(null);
        String markedByName = markedByUser != null ? markedByUser.getFirstName() + " " + markedByUser.getLastName() : "Unknown";
        
        return AttendanceResponse.builder()
                .attendanceId(attendance.getAttendanceId())
                .schoolId(attendance.getSchoolId())
                .studentId(attendance.getStudentId())
                .classId(attendance.getClassId())
                .attendanceDate(attendance.getAttendanceDate())
                .status(attendance.getStatus())
                .markedBy(attendance.getMarkedBy())
                .markedByName(markedByName)
                .markedAt(attendance.getMarkedAt())
                .notes(attendance.getNotes())
                .createdAt(attendance.getCreatedAt())
                .updatedAt(attendance.getUpdatedAt())
                .studentName(studentName)
                .studentCode(studentCode)
                .build();
    }

    private StudentAttendanceResponse convertToStudentAttendanceResponse(Attendance attendance) {
        Student student = studentRepository.findByStudentIdAndSchoolId(attendance.getStudentId(), attendance.getSchoolId()).orElse(null);
        String studentName = student != null ? student.getFirstName() + " " + student.getLastName() : "Unknown";
        String studentCode = student != null ? student.getStudentCode() : "";
        
        // Get roll number from class enrollment - simplified for now
        String rollNumber = "";
        // In a real implementation, you'd need to get the current academic year and find the enrollment
        
        User markedByUser = userRepository.findById(attendance.getMarkedBy()).orElse(null);
        String markedByName = markedByUser != null ? markedByUser.getFirstName() + " " + markedByUser.getLastName() : "Unknown";
        
        return StudentAttendanceResponse.builder()
                .studentId(attendance.getStudentId())
                .studentName(studentName)
                .studentCode(studentCode)
                .rollNumber(rollNumber)
                .attendanceDate(attendance.getAttendanceDate())
                .status(attendance.getStatus())
                .notes(attendance.getNotes())
                .markedAt(attendance.getMarkedAt())
                .markedBy(attendance.getMarkedBy())
                .markedByName(markedByName)
                .build();
    }

    private AttendanceReportSummary calculateReportSummary(List<Attendance> attendances, LocalDate startDate, LocalDate endDate) {
        int totalDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        int totalStudents = (int) attendances.stream().map(Attendance::getStudentId).distinct().count();
        int totalPresentDays = (int) attendances.stream().filter(Attendance::isPresent).count();
        int totalAbsentDays = (int) attendances.stream().filter(Attendance::isAbsent).count();
        int totalLateDays = (int) attendances.stream().filter(Attendance::isLate).count();
        int totalHalfDays = (int) attendances.stream().filter(Attendance::isHalfDay).count();
        int totalExcusedDays = (int) attendances.stream().filter(Attendance::isExcused).count();
        
        double overallAttendancePercentage = totalPresentDays > 0 ? (double) totalPresentDays / (totalPresentDays + totalAbsentDays) * 100 : 0.0;
        double averageAttendancePercentage = totalStudents > 0 ? overallAttendancePercentage : 0.0;
        
        return AttendanceReportSummary.builder()
                .totalDays(totalDays)
                .totalStudents(totalStudents)
                .totalPresentDays(totalPresentDays)
                .totalAbsentDays(totalAbsentDays)
                .totalLateDays(totalLateDays)
                .totalHalfDays(totalHalfDays)
                .totalExcusedDays(totalExcusedDays)
                .overallAttendancePercentage(overallAttendancePercentage)
                .averageAttendancePercentage(averageAttendancePercentage)
                .build();
    }
}
