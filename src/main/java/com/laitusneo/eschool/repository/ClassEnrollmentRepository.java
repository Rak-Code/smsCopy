package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.ClassEnrollment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassEnrollmentRepository extends JpaRepository<ClassEnrollment, String> {

    // Basic finders
    Optional<ClassEnrollment> findByEnrollmentIdAndSchoolId(String enrollmentId, String schoolId);
    
    Optional<ClassEnrollment> findByStudentIdAndClassIdAndAcademicYear(String studentId, String classId, Year academicYear);
    
    List<ClassEnrollment> findByStudentIdAndSchoolId(String studentId, String schoolId);

    // Current enrollment
    @Query("SELECT ce FROM ClassEnrollment ce WHERE ce.studentId = :studentId AND ce.schoolId = :schoolId " +
           "AND ce.status = 'ENROLLED' ORDER BY ce.academicYear DESC, ce.enrollmentDate DESC")
    Optional<ClassEnrollment> findCurrentEnrollmentByStudentId(@Param("studentId") String studentId, @Param("schoolId") String schoolId);

    // Class-based queries
    List<ClassEnrollment> findByClassIdAndSchoolIdAndStatus(String classId, String schoolId, ClassEnrollment.Status status);
    
    Page<ClassEnrollment> findByClassIdAndSchoolIdAndStatus(String classId, String schoolId, ClassEnrollment.Status status, Pageable pageable);
    
    List<ClassEnrollment> findByClassIdAndAcademicYearAndStatus(String classId, Year academicYear, ClassEnrollment.Status status);

    // School-based queries
    List<ClassEnrollment> findBySchoolIdAndStatus(String schoolId, ClassEnrollment.Status status);
    
    Page<ClassEnrollment> findBySchoolIdAndStatus(String schoolId, ClassEnrollment.Status status, Pageable pageable);

    // Academic year queries
    List<ClassEnrollment> findBySchoolIdAndAcademicYear(String schoolId, Year academicYear);
    
    List<ClassEnrollment> findBySchoolIdAndAcademicYearAndStatus(String schoolId, Year academicYear, ClassEnrollment.Status status);

    // Student enrollment history
    @Query("SELECT ce FROM ClassEnrollment ce WHERE ce.studentId = :studentId AND ce.schoolId = :schoolId ORDER BY ce.academicYear DESC, ce.enrollmentDate DESC")
    List<ClassEnrollment> findStudentEnrollmentHistory(@Param("studentId") String studentId, @Param("schoolId") String schoolId);

    // Count queries
    @Query("SELECT COUNT(ce) FROM ClassEnrollment ce WHERE ce.classId = :classId AND ce.status = 'ENROLLED'")
    Long countEnrolledStudentsByClassId(@Param("classId") String classId);

    @Query("SELECT COUNT(ce) FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.academicYear = :academicYear AND ce.status = 'ENROLLED'")
    Long countEnrolledStudentsBySchoolAndYear(@Param("schoolId") String schoolId, @Param("academicYear") Year academicYear);

    // Roll number queries
    List<ClassEnrollment> findByClassIdAndAcademicYearAndRollNumberIsNotNull(String classId, Year academicYear);
    
    boolean existsByClassIdAndAcademicYearAndRollNumber(String classId, Year academicYear, String rollNumber);
    
    @Query(value = "SELECT MAX(CAST(ce.roll_number AS SIGNED)) FROM class_enrollment ce WHERE ce.class_id = :classId AND ce.academic_year = :academicYear AND ce.roll_number REGEXP '^[0-9]+$'", nativeQuery = true)
    Optional<Integer> findMaxRollNumberByClassAndYear(@Param("classId") String classId, @Param("academicYear") Year academicYear);

    // Date range queries
    List<ClassEnrollment> findBySchoolIdAndEnrollmentDateBetween(String schoolId, LocalDate startDate, LocalDate endDate);

    // Multiple classes query
    @Query("SELECT ce FROM ClassEnrollment ce WHERE ce.classId IN :classIds AND ce.schoolId = :schoolId AND ce.status = :status")
    List<ClassEnrollment> findByClassIdsAndSchoolIdAndStatus(@Param("classIds") List<String> classIds, 
                                                            @Param("schoolId") String schoolId, 
                                                            @Param("status") ClassEnrollment.Status status);

    // Student IDs for a class
    @Query("SELECT ce.studentId FROM ClassEnrollment ce WHERE ce.classId = :classId AND ce.academicYear = :academicYear AND ce.status = 'ENROLLED'")
    List<String> findStudentIdsByClassAndYear(@Param("classId") String classId, @Param("academicYear") Year academicYear);

    // Enrollment with student details
    @Query("SELECT ce, s.firstName, s.lastName, s.studentCode, s.admissionNumber, s.profileImageUrl " +
           "FROM ClassEnrollment ce JOIN Student s ON ce.studentId = s.studentId " +
           "WHERE ce.classId = :classId AND ce.academicYear = :academicYear AND ce.status = 'ENROLLED' " +
           "ORDER BY ce.rollNumber ASC, s.firstName ASC")
    List<Object[]> findEnrollmentWithStudentDetailsByClassAndYear(@Param("classId") String classId, @Param("academicYear") Year academicYear);

    // Transfer and completion queries
    List<ClassEnrollment> findBySchoolIdAndStatusIn(String schoolId, List<ClassEnrollment.Status> statuses);

    @Query("SELECT ce FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.status = 'TRANSFERRED' AND ce.enrollmentDate >= :fromDate")
    List<ClassEnrollment> findRecentTransfers(@Param("schoolId") String schoolId, @Param("fromDate") LocalDate fromDate);

    @Query("SELECT ce FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.status = 'COMPLETED' AND ce.academicYear = :academicYear")
    List<ClassEnrollment> findCompletedEnrollmentsByYear(@Param("schoolId") String schoolId, @Param("academicYear") Year academicYear);

    // Validation queries
    boolean existsByStudentIdAndClassIdAndAcademicYearAndStatus(String studentId, String classId, Year academicYear, ClassEnrollment.Status status);

    // Class capacity queries
    @Query("SELECT ce.classId, COUNT(ce) FROM ClassEnrollment ce WHERE ce.classId IN :classIds AND ce.status = 'ENROLLED' GROUP BY ce.classId")
    List<Object[]> countEnrolledStudentsByClasses(@Param("classIds") List<String> classIds);

    // Statistics queries
    @Query("SELECT ce.academicYear, COUNT(ce) FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.status = 'ENROLLED' GROUP BY ce.academicYear ORDER BY ce.academicYear DESC")
    List<Object[]> getEnrollmentStatisticsByYear(@Param("schoolId") String schoolId);

    @Query("SELECT ce.classId, COUNT(ce) FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.academicYear = :academicYear AND ce.status = 'ENROLLED' GROUP BY ce.classId")
    List<Object[]> getEnrollmentStatisticsByClass(@Param("schoolId") String schoolId, @Param("academicYear") Year academicYear);

    // Bulk operations
    @Query("SELECT ce.enrollmentId FROM ClassEnrollment ce WHERE ce.classId = :classId AND ce.academicYear = :academicYear AND ce.status = :status")
    List<String> findEnrollmentIdsByClassYearAndStatus(@Param("classId") String classId, 
                                                      @Param("academicYear") Year academicYear, 
                                                      @Param("status") ClassEnrollment.Status status);

    // Class promotion queries
    @Query("SELECT ce FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.academicYear = :academicYear AND ce.status = 'ENROLLED'")
    List<ClassEnrollment> findStudentsEligibleForPromotion(@Param("schoolId") String schoolId, @Param("academicYear") Year academicYear);

    // Dropout analysis
    @Query("SELECT ce FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.status = 'DROPPED' AND ce.enrollmentDate >= :fromDate")
    List<ClassEnrollment> findDropoutsSince(@Param("schoolId") String schoolId, @Param("fromDate") LocalDate fromDate);

    // Enrollment trends
    @Query("SELECT DATE(ce.enrollmentDate), COUNT(ce) FROM ClassEnrollment ce WHERE ce.schoolId = :schoolId AND ce.enrollmentDate BETWEEN :startDate AND :endDate GROUP BY DATE(ce.enrollmentDate) ORDER BY DATE(ce.enrollmentDate)")
    List<Object[]> getEnrollmentTrends(@Param("schoolId") String schoolId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
