package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, String> {



    // Basic finders
    Optional<Attendance> findByAttendanceIdAndSchoolId(String attendanceId, String schoolId);

    Optional<Attendance> findByStudentIdAndAttendanceDate(String studentId, LocalDate attendanceDate);

    Optional<Attendance> findByStudentIdAndAttendanceDateAndSchoolId(String studentId, LocalDate attendanceDate, String schoolId);

    // Student-based queries
    List<Attendance> findByStudentIdAndSchoolId(String studentId, String schoolId);

    Page<Attendance> findByStudentIdAndSchoolId(String studentId, String schoolId, Pageable pageable);

    List<Attendance> findByStudentIdAndSchoolIdOrderByAttendanceDateDesc(String studentId, String schoolId);

    // Date range queries for student
    List<Attendance> findByStudentIdAndSchoolIdAndAttendanceDateBetween(String studentId, String schoolId, LocalDate startDate, LocalDate endDate);

    Page<Attendance> findByStudentIdAndSchoolIdAndAttendanceDateBetween(String studentId, String schoolId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    // Class-based queries
    List<Attendance> findByClassIdAndSchoolIdAndAttendanceDate(String classId, String schoolId, LocalDate attendanceDate);

    List<Attendance> findByClassIdAndSchoolIdAndAttendanceDateBetween(String classId, String schoolId, LocalDate startDate, LocalDate endDate);

    Page<Attendance> findByClassIdAndSchoolIdAndAttendanceDateBetween(String classId, String schoolId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    // School-based queries
    List<Attendance> findBySchoolIdAndAttendanceDate(String schoolId, LocalDate attendanceDate);

    List<Attendance> findBySchoolIdAndAttendanceDateBetween(String schoolId, LocalDate startDate, LocalDate endDate);

    Page<Attendance> findBySchoolIdAndAttendanceDateBetween(String schoolId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    // Status-based queries
    List<Attendance> findBySchoolIdAndStatus(String schoolId, Attendance.Status status);

    List<Attendance> findByClassIdAndSchoolIdAndAttendanceDateAndStatus(String classId, String schoolId, LocalDate attendanceDate, Attendance.Status status);

    List<Attendance> findByStudentIdAndSchoolIdAndStatus(String studentId, String schoolId, Attendance.Status status);

    // Marked by queries
    List<Attendance> findByMarkedByAndSchoolId(String markedBy, String schoolId);

    List<Attendance> findByMarkedByAndSchoolIdAndAttendanceDate(String markedBy, String schoolId, LocalDate attendanceDate);

    // Count queries
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.studentId = :studentId AND a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate")
    Long countAttendanceByStudentAndDateRange(@Param("studentId") String studentId, @Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.studentId = :studentId AND a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate AND a.status = :status")
    Long countAttendanceByStudentDateRangeAndStatus(@Param("studentId") String studentId, @Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("status") Attendance.Status status);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.classId = :classId AND a.schoolId = :schoolId AND a.attendanceDate = :attendanceDate")
    Long countAttendanceByClassAndDate(@Param("classId") String classId, @Param("schoolId") String schoolId, @Param("attendanceDate") LocalDate attendanceDate);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.classId = :classId AND a.schoolId = :schoolId AND a.attendanceDate = :attendanceDate AND a.status = :status")
    Long countAttendanceByClassDateAndStatus(@Param("classId") String classId, @Param("schoolId") String schoolId, @Param("attendanceDate") LocalDate attendanceDate, @Param("status") Attendance.Status status);

    // Attendance statistics queries
    @Query("SELECT a.status, COUNT(a) FROM Attendance a WHERE a.studentId = :studentId AND a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate GROUP BY a.status")
    List<Object[]> getAttendanceStatsByStudent(@Param("studentId") String studentId, @Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT a.attendanceDate, a.status, COUNT(a) FROM Attendance a WHERE a.classId = :classId AND a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate GROUP BY a.attendanceDate, a.status ORDER BY a.attendanceDate")
    List<Object[]> getAttendanceStatsByClassAndDateRange(@Param("classId") String classId, @Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT a.attendanceDate, COUNT(a) as total, " +
           "SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) as present, " +
           "SUM(CASE WHEN a.status = 'ABSENT' THEN 1 ELSE 0 END) as absent " +
           "FROM Attendance a WHERE a.classId = :classId AND a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate " +
           "GROUP BY a.attendanceDate ORDER BY a.attendanceDate")
    List<Object[]> getDailyAttendanceSummaryByClass(@Param("classId") String classId, @Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Student attendance percentage
    @Query("SELECT " +
           "COUNT(a) as totalDays, " +
           "SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) as presentDays, " +
           "SUM(CASE WHEN a.status = 'ABSENT' THEN 1 ELSE 0 END) as absentDays, " +
           "SUM(CASE WHEN a.status = 'LATE' THEN 1 ELSE 0 END) as lateDays, " +
           "SUM(CASE WHEN a.status = 'HALF_DAY' THEN 1 ELSE 0 END) as halfDays, " +
           "SUM(CASE WHEN a.status = 'EXCUSED' THEN 1 ELSE 0 END) as excusedDays " +
           "FROM Attendance a WHERE a.studentId = :studentId AND a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate")
    Object[] getStudentAttendanceSummary(@Param("studentId") String studentId, @Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Multiple students attendance
    @Query("SELECT a.studentId, " +
           "COUNT(a) as totalDays, " +
           "SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) as presentDays, " +
           "SUM(CASE WHEN a.status = 'ABSENT' THEN 1 ELSE 0 END) as absentDays " +
           "FROM Attendance a WHERE a.studentId IN :studentIds AND a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate " +
           "GROUP BY a.studentId")
    List<Object[]> getMultipleStudentsAttendanceSummary(@Param("studentIds") List<String> studentIds, @Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Recent attendance
    @Query("SELECT a FROM Attendance a WHERE a.studentId = :studentId AND a.schoolId = :schoolId ORDER BY a.attendanceDate DESC")
    List<Attendance> findRecentAttendanceByStudent(@Param("studentId") String studentId, @Param("schoolId") String schoolId, Pageable pageable);

    // Class attendance for specific date with student details
    @Query("SELECT a, s.firstName, s.lastName, s.studentCode, ce.rollNumber " +
           "FROM Attendance a " +
           "JOIN Student s ON a.studentId = s.studentId " +
           "LEFT JOIN ClassEnrollment ce ON a.studentId = ce.studentId AND ce.classId = a.classId AND ce.status = 'ENROLLED' " +
           "WHERE a.classId = :classId AND a.schoolId = :schoolId AND a.attendanceDate = :attendanceDate " +
           "ORDER BY ce.rollNumber ASC, s.firstName ASC")
    List<Object[]> findClassAttendanceWithStudentDetails(@Param("classId") String classId, @Param("schoolId") String schoolId, @Param("attendanceDate") LocalDate attendanceDate);

    // Validation queries
    boolean existsByStudentIdAndAttendanceDate(String studentId, LocalDate attendanceDate);

    boolean existsByStudentIdAndAttendanceDateAndSchoolId(String studentId, LocalDate attendanceDate, String schoolId);

    // Bulk operations support
    @Query("SELECT a.attendanceId FROM Attendance a WHERE a.classId = :classId AND a.schoolId = :schoolId AND a.attendanceDate = :attendanceDate")
    List<String> findAttendanceIdsByClassAndDate(@Param("classId") String classId, @Param("schoolId") String schoolId, @Param("attendanceDate") LocalDate attendanceDate);

    @Query("SELECT a.studentId FROM Attendance a WHERE a.classId = :classId AND a.schoolId = :schoolId AND a.attendanceDate = :attendanceDate")
    List<String> findStudentIdsWithAttendanceByClassAndDate(@Param("classId") String classId, @Param("schoolId") String schoolId, @Param("attendanceDate") LocalDate attendanceDate);

    // Missing attendance (students without attendance for a specific date)
    @Query("SELECT ce.studentId FROM ClassEnrollment ce WHERE ce.classId = :classId AND ce.status = 'ENROLLED' " +
           "AND ce.studentId NOT IN (SELECT a.studentId FROM Attendance a WHERE a.classId = :classId AND a.attendanceDate = :attendanceDate)")
    List<String> findStudentsWithoutAttendance(@Param("classId") String classId, @Param("attendanceDate") LocalDate attendanceDate);

    // Attendance trends
    @Query("SELECT a.attendanceDate, " +
           "COUNT(a) as total, " +
           "SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) as present " +
           "FROM Attendance a WHERE a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate " +
           "GROUP BY a.attendanceDate ORDER BY a.attendanceDate")
    List<Object[]> getSchoolAttendanceTrends(@Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Low attendance students - Fixed HAVING clause to use full expression instead of alias
    @Query("SELECT a.studentId, " +
           "COUNT(a) as totalDays, " +
           "SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) as presentDays, " +
           "(SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) * 100.0 / COUNT(a)) as attendancePercentage " +
           "FROM Attendance a WHERE a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate " +
           "GROUP BY a.studentId " +
           "HAVING (SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) * 100.0 / COUNT(a)) < :threshold " +
           "ORDER BY (SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) * 100.0 / COUNT(a)) ASC")
    List<Object[]> findLowAttendanceStudents(@Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("threshold") Double threshold);

    // Monthly attendance summary - Using FUNCTION for database portability
    @Query("SELECT FUNCTION('YEAR', a.attendanceDate), FUNCTION('MONTH', a.attendanceDate), " +
           "COUNT(a) as total, " +
           "SUM(CASE WHEN a.status IN ('PRESENT', 'LATE') THEN 1 ELSE 0 END) as present " +
           "FROM Attendance a WHERE a.schoolId = :schoolId AND a.attendanceDate BETWEEN :startDate AND :endDate " +
           "GROUP BY FUNCTION('YEAR', a.attendanceDate), FUNCTION('MONTH', a.attendanceDate) " +
           "ORDER BY FUNCTION('YEAR', a.attendanceDate), FUNCTION('MONTH', a.attendanceDate)")
    List<Object[]> getMonthlyAttendanceSummary(@Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
