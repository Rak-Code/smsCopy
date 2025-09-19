package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.Student;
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
public interface StudentRepository extends JpaRepository<Student, String> {

    // Basic finders
    Optional<Student> findByStudentIdAndSchoolId(String studentId, String schoolId);
    
    Optional<Student> findByAdmissionNumberAndSchoolId(String admissionNumber, String schoolId);
    
    Optional<Student> findByStudentCodeAndSchoolId(String studentCode, String schoolId);
    
    Optional<Student> findByUserIdAndSchoolId(String userId, String schoolId);

    List<Student> findBySchoolIdAndStatus(String schoolId, Student.Status status);

    // School-based queries
    List<Student> findBySchoolId(String schoolId);
    
    Page<Student> findBySchoolId(String schoolId, Pageable pageable);
    
    Page<Student> findBySchoolIdAndStatus(String schoolId, Student.Status status, Pageable pageable);

    // Academic year queries
    List<Student> findBySchoolIdAndAcademicYearAdmitted(String schoolId, Year academicYear);
    
    Page<Student> findBySchoolIdAndAcademicYearAdmitted(String schoolId, Year academicYear, Pageable pageable);

    // Gender-based queries
    List<Student> findBySchoolIdAndGender(String schoolId, Student.Gender gender);
    
    Page<Student> findBySchoolIdAndGender(String schoolId, Student.Gender gender, Pageable pageable);

    // Religion-based queries
    List<Student> findBySchoolIdAndReligion(String schoolId, String religion);
    
    Page<Student> findBySchoolIdAndReligion(String schoolId, String religion, Pageable pageable);

    // Guardian city (village-wise) queries
    List<Student> findBySchoolIdAndGuardianCity(String schoolId, String guardianCity);
    
    Page<Student> findBySchoolIdAndGuardianCity(String schoolId, String guardianCity, Pageable pageable);

    // Caste category queries
    List<Student> findBySchoolIdAndCasteCategory(String schoolId, Student.CasteCategory casteCategory);
    
    Page<Student> findBySchoolIdAndCasteCategory(String schoolId, Student.CasteCategory casteCategory, Pageable pageable);

    // Fee category queries
    List<Student> findBySchoolIdAndFeeCategory(String schoolId, String feeCategory);
    
    Page<Student> findBySchoolIdAndFeeCategory(String schoolId, String feeCategory, Pageable pageable);

    // Transportation queries
    List<Student> findBySchoolIdAndTransportationMode(String schoolId, Student.TransportationMode transportationMode);

    // Scholarship queries
    List<Student> findBySchoolIdAndScholarshipPercentageGreaterThan(String schoolId, Double percentage);
    
    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId AND s.scholarshipPercentage > 0")
    List<Student> findStudentsWithScholarship(@Param("schoolId") String schoolId);

    // RFID card queries
    List<Student> findBySchoolIdAndRfidCardNumberIsNotNull(String schoolId);
    
    List<Student> findBySchoolIdAndRfidCardNumberIsNull(String schoolId);
    
    Optional<Student> findByRfidCardNumber(String rfidCardNumber);

    // Search queries
    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId AND " +
           "(LOWER(s.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.admissionNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Student> searchStudents(@Param("schoolId") String schoolId, 
                                @Param("searchTerm") String searchTerm, 
                                Pageable pageable);

    // Complex filter query
    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId " +
           "AND (:status IS NULL OR s.status = :status) " +
           "AND (:gender IS NULL OR s.gender = :gender) " +
           "AND (:religion IS NULL OR s.religion = :religion) " +
           "AND (:guardianCity IS NULL OR s.guardianCity = :guardianCity) " +
           "AND (:casteCategory IS NULL OR s.casteCategory = :casteCategory) " +
           "AND (:feeCategory IS NULL OR s.feeCategory = :feeCategory) " +
           "AND (:transportationMode IS NULL OR s.transportationMode = :transportationMode) " +
           "AND (:academicYear IS NULL OR s.academicYearAdmitted = :academicYear) " +
           "AND (:hasScholarship IS NULL OR " +
           "     (:hasScholarship = true AND s.scholarshipPercentage > 0) OR " +
           "     (:hasScholarship = false AND s.scholarshipPercentage = 0))")
    Page<Student> findStudentsWithFilters(@Param("schoolId") String schoolId,
                                         @Param("status") Student.Status status,
                                         @Param("gender") Student.Gender gender,
                                         @Param("religion") String religion,
                                         @Param("guardianCity") String guardianCity,
                                         @Param("casteCategory") Student.CasteCategory casteCategory,
                                         @Param("feeCategory") String feeCategory,
                                         @Param("transportationMode") Student.TransportationMode transportationMode,
                                         @Param("academicYear") Year academicYear,
                                         @Param("hasScholarship") Boolean hasScholarship,
                                         Pageable pageable);

    // Statistics queries
    @Query("SELECT COUNT(s) FROM Student s WHERE s.schoolId = :schoolId AND s.status = :status")
    Long countBySchoolIdAndStatus(@Param("schoolId") String schoolId, @Param("status") Student.Status status);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.schoolId = :schoolId AND s.gender = :gender")
    Long countBySchoolIdAndGender(@Param("schoolId") String schoolId, @Param("gender") Student.Gender gender);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.schoolId = :schoolId AND s.scholarshipPercentage > 0")
    Long countStudentsWithScholarship(@Param("schoolId") String schoolId);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.schoolId = :schoolId AND s.rfidCardNumber IS NOT NULL")
    Long countStudentsWithRfidCard(@Param("schoolId") String schoolId);

    @Query("SELECT AVG(YEAR(CURRENT_DATE) - YEAR(s.dateOfBirth)) FROM Student s WHERE s.schoolId = :schoolId")
    Double getAverageAge(@Param("schoolId") String schoolId);

    // Date range queries
    List<Student> findBySchoolIdAndAdmissionDateBetween(String schoolId, LocalDate startDate, LocalDate endDate);

    // Bulk operations support
    @Query("SELECT s.studentId FROM Student s WHERE s.schoolId = :schoolId AND s.status = :status")
    List<String> findStudentIdsBySchoolIdAndStatus(@Param("schoolId") String schoolId, @Param("status") Student.Status status);

    // Validation queries
    boolean existsBySchoolIdAndAdmissionNumber(String schoolId, String admissionNumber);
    
    boolean existsBySchoolIdAndStudentCode(String schoolId, String studentCode);
    
    boolean existsByRfidCardNumber(String rfidCardNumber);

    // Custom queries for enrollment
    @Query("SELECT s FROM Student s WHERE s.studentId IN :studentIds AND s.schoolId = :schoolId")
    List<Student> findByStudentIdsAndSchoolId(@Param("studentIds") List<String> studentIds, @Param("schoolId") String schoolId);

    // Graduation and leaving students
    List<Student> findBySchoolIdAndStatusAndGraduationDateBetween(String schoolId, Student.Status status, LocalDate startDate, LocalDate endDate);

    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId AND s.status IN :statuses")
    List<Student> findBySchoolIdAndStatusIn(@Param("schoolId") String schoolId, @Param("statuses") List<Student.Status> statuses);

    // Recent admissions
    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId AND s.admissionDate >= :fromDate ORDER BY s.admissionDate DESC")
    List<Student> findRecentAdmissions(@Param("schoolId") String schoolId, @Param("fromDate") LocalDate fromDate);

    // Students without enrollment (for reports)
    @Query("SELECT s FROM Student s WHERE s.schoolId = :schoolId AND s.status = 'ACTIVE' " +
           "AND NOT EXISTS (SELECT 1 FROM ClassEnrollment ce WHERE ce.studentId = s.studentId AND ce.status = 'ENROLLED')")
    List<Student> findActiveStudentsWithoutEnrollment(@Param("schoolId") String schoolId);
}
