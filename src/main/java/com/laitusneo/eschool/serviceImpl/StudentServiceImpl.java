package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.dto.student.StudentDtos.*;
import com.laitusneo.eschool.entity.ClassEnrollment;
import com.laitusneo.eschool.entity.Student;
import com.laitusneo.eschool.entity.User;
import com.laitusneo.eschool.repository.ClassEnrollmentRepository;
import com.laitusneo.eschool.repository.StudentRepository;
import com.laitusneo.eschool.repository.UserRepository;
import com.laitusneo.eschool.service.StudentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final ClassEnrollmentRepository classEnrollmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public StudentResponse registerStudent(StudentRegistrationRequest request) {
        log.info("Registering new student with admission number: {}", request.getAdmissionNumber());

        // Validate unique constraints
        if (request.getAdmissionNumber() != null && 
            studentRepository.existsBySchoolIdAndAdmissionNumber(request.getSchoolId(), request.getAdmissionNumber())) {
            throw new IllegalArgumentException("Student with admission number " + request.getAdmissionNumber() + " already exists");
        }

        // Create User first
        User user = User.builder()
                .schoolId(request.getSchoolId())
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .salt(generateSalt())
                .role(User.Role.STUDENT)
                .status(User.Status.ACTIVE)
                .build();
        
        User savedUser = userRepository.save(user);

        // Create Student
        Student student = Student.builder()
                .schoolId(request.getSchoolId())
                .userId(savedUser.getUserId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .middleName(request.getMiddleName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .bloodGroup(request.getBloodGroup())
                .nationality(request.getNationality())
                .religion(request.getReligion())
                .casteCategory(request.getCasteCategory())
                .admissionNumber(request.getAdmissionNumber())
                .admissionDate(request.getAdmissionDate())
                .academicYearAdmitted(request.getAcademicYearAdmitted())
                .previousSchoolName(request.getPreviousSchoolName())
                .previousClass(request.getPreviousClass())
                .transferCertificateNumber(request.getTransferCertificateNumber())
                .guardianName(request.getGuardianName())
                .guardianRelation(request.getGuardianRelation())
                .guardianOccupation(request.getGuardianOccupation())
                .guardianPhone(request.getGuardianPhone())
                .guardianEmail(request.getGuardianEmail())
                .guardianAddressLine1(request.getGuardianAddressLine1())
                .guardianAddressLine2(request.getGuardianAddressLine2())
                .guardianCity(request.getGuardianCity())
                .guardianState(request.getGuardianState())
                .guardianPostalCode(request.getGuardianPostalCode())
                .guardianCountry(request.getGuardianCountry() != null ? request.getGuardianCountry() : "US")
                .emergencyContactName(request.getEmergencyContactName())
                .emergencyContactPhone(request.getEmergencyContactPhone())
                .emergencyContactRelation(request.getEmergencyContactRelation())
                .medicalConditions(request.getMedicalConditions())
                .allergies(request.getAllergies())
                .medications(request.getMedications())
                .transportationMode(request.getTransportationMode() != null ? request.getTransportationMode() : Student.TransportationMode.PRIVATE)
                .busRouteId(request.getBusRouteId())
                .feeCategory(request.getFeeCategory() != null ? request.getFeeCategory() : "REGULAR")
                .scholarshipPercentage(request.getScholarshipPercentage() != null ? java.math.BigDecimal.valueOf(request.getScholarshipPercentage()) : java.math.BigDecimal.ZERO)
                .status(Student.Status.ACTIVE)
                .profileImageUrl(request.getProfileImageUrl())
                .build();

        Student savedStudent = studentRepository.save(student);
        log.info("Student registered successfully with ID: {}", savedStudent.getStudentId());

        return mapToStudentResponse(savedStudent, null);
    }

    @Override
    public StudentResponse updateStudent(String studentId, String schoolId, StudentUpdateRequest request) {
        log.info("Updating student: {}", studentId);

        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        // Update fields if provided
        if (request.getFirstName() != null) student.setFirstName(request.getFirstName());
        if (request.getLastName() != null) student.setLastName(request.getLastName());
        if (request.getMiddleName() != null) student.setMiddleName(request.getMiddleName());
        if (request.getDateOfBirth() != null) student.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null) student.setGender(request.getGender());
        if (request.getBloodGroup() != null) student.setBloodGroup(request.getBloodGroup());
        if (request.getNationality() != null) student.setNationality(request.getNationality());
        if (request.getReligion() != null) student.setReligion(request.getReligion());
        if (request.getCasteCategory() != null) student.setCasteCategory(request.getCasteCategory());
        if (request.getGuardianName() != null) student.setGuardianName(request.getGuardianName());
        if (request.getGuardianRelation() != null) student.setGuardianRelation(request.getGuardianRelation());
        if (request.getGuardianOccupation() != null) student.setGuardianOccupation(request.getGuardianOccupation());
        if (request.getGuardianPhone() != null) student.setGuardianPhone(request.getGuardianPhone());
        if (request.getGuardianEmail() != null) student.setGuardianEmail(request.getGuardianEmail());
        if (request.getGuardianAddressLine1() != null) student.setGuardianAddressLine1(request.getGuardianAddressLine1());
        if (request.getGuardianAddressLine2() != null) student.setGuardianAddressLine2(request.getGuardianAddressLine2());
        if (request.getGuardianCity() != null) student.setGuardianCity(request.getGuardianCity());
        if (request.getGuardianState() != null) student.setGuardianState(request.getGuardianState());
        if (request.getGuardianPostalCode() != null) student.setGuardianPostalCode(request.getGuardianPostalCode());
        if (request.getGuardianCountry() != null) student.setGuardianCountry(request.getGuardianCountry());
        if (request.getEmergencyContactName() != null) student.setEmergencyContactName(request.getEmergencyContactName());
        if (request.getEmergencyContactPhone() != null) student.setEmergencyContactPhone(request.getEmergencyContactPhone());
        if (request.getEmergencyContactRelation() != null) student.setEmergencyContactRelation(request.getEmergencyContactRelation());
        if (request.getMedicalConditions() != null) student.setMedicalConditions(request.getMedicalConditions());
        if (request.getAllergies() != null) student.setAllergies(request.getAllergies());
        if (request.getMedications() != null) student.setMedications(request.getMedications());
        if (request.getTransportationMode() != null) student.setTransportationMode(request.getTransportationMode());
        if (request.getBusRouteId() != null) student.setBusRouteId(request.getBusRouteId());
        if (request.getFeeCategory() != null) student.setFeeCategory(request.getFeeCategory());
        if (request.getScholarshipPercentage() != null) student.setScholarshipPercentage(java.math.BigDecimal.valueOf(request.getScholarshipPercentage()));
        if (request.getStatus() != null) student.setStatus(request.getStatus());
        if (request.getProfileImageUrl() != null) student.setProfileImageUrl(request.getProfileImageUrl());
        if (request.getRfidCardNumber() != null) {
            student.setRfidCardNumber(request.getRfidCardNumber());
            student.setRfidCardAssignedAt(LocalDateTime.now());
        }

        Student updatedStudent = studentRepository.save(student);
        log.info("Student updated successfully: {}", studentId);

        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(studentId, schoolId);
        return mapToStudentResponse(updatedStudent, currentEnrollment.orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(String studentId, String schoolId) {
        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(studentId, schoolId);
        return mapToStudentResponse(student, currentEnrollment.orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByAdmissionNumber(String admissionNumber, String schoolId) {
        Student student = studentRepository.findByAdmissionNumberAndSchoolId(admissionNumber, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with admission number: " + admissionNumber));

        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(student.getStudentId(), schoolId);
        return mapToStudentResponse(student, currentEnrollment.orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByStudentCode(String studentCode, String schoolId) {
        Student student = studentRepository.findByStudentCodeAndSchoolId(studentCode, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with student code: " + studentCode));

        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(student.getStudentId(), schoolId);
        return mapToStudentResponse(student, currentEnrollment.orElse(null));
    }

    @Override
    public void deleteStudent(String studentId, String schoolId) {
        log.info("Deleting student: {}", studentId);

        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        // Soft delete by updating status
        student.setStatus(Student.Status.INACTIVE);
        studentRepository.save(student);

        log.info("Student deleted successfully: {}", studentId);
    }

    @Override
    public StudentEnrollmentResponse enrollStudent(StudentEnrollmentRequest request) {
        log.info("Enrolling student: {} in class: {}", request.getStudentId(), request.getClassId());

        // Validate student exists
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + request.getStudentId()));

        // Check if already enrolled
        Optional<ClassEnrollment> existingEnrollment = classEnrollmentRepository
                .findByStudentIdAndClassIdAndAcademicYear(request.getStudentId(), request.getClassId(), request.getAcademicYear());

        if (existingEnrollment.isPresent() && existingEnrollment.get().getStatus() == ClassEnrollment.Status.ENROLLED) {
            throw new IllegalArgumentException("Student is already enrolled in this class for the academic year");
        }

        // Validate roll number uniqueness if provided
        if (request.getRollNumber() != null && 
            classEnrollmentRepository.existsByClassIdAndAcademicYearAndRollNumber(request.getClassId(), request.getAcademicYear(), request.getRollNumber())) {
            throw new IllegalArgumentException("Roll number " + request.getRollNumber() + " is already assigned in this class");
        }

        ClassEnrollment enrollment = ClassEnrollment.builder()
                .schoolId(student.getSchoolId())
                .studentId(request.getStudentId())
                .classId(request.getClassId())
                .academicYear(request.getAcademicYear())
                .enrollmentDate(request.getEnrollmentDate() != null ? request.getEnrollmentDate() : java.time.LocalDate.now())
                .rollNumber(request.getRollNumber())
                .status(ClassEnrollment.Status.ENROLLED)
                .build();

        ClassEnrollment savedEnrollment = classEnrollmentRepository.save(enrollment);
        log.info("Student enrolled successfully: {}", savedEnrollment.getEnrollmentId());

        return mapToEnrollmentResponse(savedEnrollment);
    }

    @Override
    public StudentEnrollmentResponse updateEnrollment(String enrollmentId, String schoolId, StudentEnrollmentRequest request) {
        ClassEnrollment enrollment = classEnrollmentRepository.findByEnrollmentIdAndSchoolId(enrollmentId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found with ID: " + enrollmentId));

        // Update fields if provided
        if (request.getClassId() != null) enrollment.setClassId(request.getClassId());
        if (request.getAcademicYear() != null) enrollment.setAcademicYear(request.getAcademicYear());
        if (request.getEnrollmentDate() != null) enrollment.setEnrollmentDate(request.getEnrollmentDate());
        if (request.getRollNumber() != null) {
            // Validate roll number uniqueness
            if (classEnrollmentRepository.existsByClassIdAndAcademicYearAndRollNumber(
                    enrollment.getClassId(), enrollment.getAcademicYear(), request.getRollNumber())) {
                throw new IllegalArgumentException("Roll number " + request.getRollNumber() + " is already assigned in this class");
            }
            enrollment.setRollNumber(request.getRollNumber());
        }

        ClassEnrollment updatedEnrollment = classEnrollmentRepository.save(enrollment);
        return mapToEnrollmentResponse(updatedEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentEnrollmentResponse> getStudentEnrollmentHistory(String studentId, String schoolId) {
        List<ClassEnrollment> enrollments = classEnrollmentRepository.findStudentEnrollmentHistory(studentId, schoolId);
        return enrollments.stream()
                .map(this::mapToEnrollmentResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentEnrollmentResponse getCurrentEnrollment(String studentId, String schoolId) {
        ClassEnrollment enrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(studentId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("No current enrollment found for student: " + studentId));
        
        return mapToEnrollmentResponse(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentListResponse getStudents(String schoolId, StudentFilterRequest filterRequest) {
        Sort sort = Sort.by(Sort.Direction.fromString(filterRequest.getSortDirection()), filterRequest.getSortBy());
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getSize(), sort);

        Page<Student> studentPage;
        
        if (filterRequest.getSearchTerm() != null && !filterRequest.getSearchTerm().trim().isEmpty()) {
            studentPage = studentRepository.searchStudents(schoolId, filterRequest.getSearchTerm().trim(), pageable);
        } else {
            studentPage = studentRepository.findStudentsWithFilters(
                    schoolId,
                    filterRequest.getStatus(),
                    filterRequest.getGender(),
                    filterRequest.getReligion(),
                    filterRequest.getGuardianCity(),
                    filterRequest.getCasteCategory(),
                    filterRequest.getFeeCategory(),
                    filterRequest.getTransportationMode(),
                    filterRequest.getAcademicYear(),
                    filterRequest.getHasScholarship(),
                    pageable
            );
        }

        List<StudentSummaryResponse> studentSummaries = studentPage.getContent().stream()
                .map(this::mapToStudentSummaryResponse)
                .collect(Collectors.toList());

        return StudentListResponse.builder()
                .students(studentSummaries)
                .totalElements((int) studentPage.getTotalElements())
                .totalPages(studentPage.getTotalPages())
                .currentPage(studentPage.getNumber())
                .pageSize(studentPage.getSize())
                .hasNext(studentPage.hasNext())
                .hasPrevious(studentPage.hasPrevious())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentListResponse searchStudents(String schoolId, String searchTerm, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("firstName").ascending());
        Page<Student> studentPage = studentRepository.searchStudents(schoolId, searchTerm, pageable);

        List<StudentSummaryResponse> studentSummaries = studentPage.getContent().stream()
                .map(this::mapToStudentSummaryResponse)
                .collect(Collectors.toList());

        return StudentListResponse.builder()
                .students(studentSummaries)
                .totalElements((int) studentPage.getTotalElements())
                .totalPages(studentPage.getTotalPages())
                .currentPage(studentPage.getNumber())
                .pageSize(studentPage.getSize())
                .hasNext(studentPage.hasNext())
                .hasPrevious(studentPage.hasPrevious())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentSummaryResponse> getStudentsByClass(String classId, String schoolId, Year academicYear) {
        List<ClassEnrollment> enrollments = classEnrollmentRepository.findByClassIdAndAcademicYearAndStatus(
                classId, academicYear, ClassEnrollment.Status.ENROLLED);

        return enrollments.stream()
                .map(enrollment -> {
                    Student student = studentRepository.findById(enrollment.getStudentId()).orElse(null);
                    return student != null ? mapToStudentSummaryResponse(student) : null;
                })
                .filter(summary -> summary != null)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentSummaryResponse> getActiveStudents(String schoolId) {
        List<Student> students = studentRepository.findBySchoolIdAndStatus(schoolId, Student.Status.ACTIVE);
        return students.stream()
                .map(this::mapToStudentSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportResponse generateStudentReport(String schoolId, StudentFilterRequest filterRequest) {
        List<Student> students = getFilteredStudents(schoolId, filterRequest);
        
        List<StudentResponse> studentResponses = students.stream()
                .map(student -> mapToStudentResponse(student, null))
                .collect(Collectors.toList());

        StudentReportSummary summary = generateReportSummary(students);

        return StudentReportResponse.builder()
                .reportType("COMPREHENSIVE")
                .reportTitle("Student Report - " + java.time.LocalDate.now())
                .generatedAt(LocalDateTime.now())
                .generatedBy("System")
                .filters(filterRequest)
                .students(studentResponses)
                .summary(summary)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportResponse getStudentsByGender(String schoolId, String gender) {
        List<Student> students = studentRepository.findBySchoolIdAndGender(schoolId, Student.Gender.valueOf(gender));
        return buildStudentReport("GENDER_WISE", "Students by Gender - " + gender, students);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportResponse getStudentsByReligion(String schoolId, String religion) {
        List<Student> students = studentRepository.findBySchoolIdAndReligion(schoolId, religion);
        return buildStudentReport("RELIGION_WISE", "Students by Religion - " + religion, students);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportResponse getStudentsByVillage(String schoolId, String village) {
        List<Student> students = studentRepository.findBySchoolIdAndGuardianCity(schoolId, village);
        return buildStudentReport("VILLAGE_WISE", "Students by Village - " + village, students);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportResponse getStudentsWithScholarship(String schoolId) {
        List<Student> students = studentRepository.findStudentsWithScholarship(schoolId);
        return buildStudentReport("SCHOLARSHIP", "Students with Scholarship", students);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportResponse getStudentsByStatus(String schoolId, String status) {
        List<Student> students = studentRepository.findBySchoolIdAndStatus(schoolId, Student.Status.valueOf(status));
        return buildStudentReport("STATUS_WISE", "Students by Status - " + status, students);
    }

    @Override
    public StudentResponse assignRfidCard(String studentId, String schoolId, String rfidCardNumber) {
        log.info("Assigning RFID card to student: {}", studentId);

        // Check if RFID card is already in use
        if (studentRepository.existsByRfidCardNumber(rfidCardNumber)) {
            throw new IllegalArgumentException("RFID card number is already assigned to another student");
        }

        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        student.setRfidCardNumber(rfidCardNumber);
        student.setRfidCardAssignedAt(LocalDateTime.now());

        Student updatedStudent = studentRepository.save(student);
        log.info("RFID card assigned successfully to student: {}", studentId);

        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(studentId, schoolId);
        return mapToStudentResponse(updatedStudent, currentEnrollment.orElse(null));
    }

    @Override
    public StudentResponse removeRfidCard(String studentId, String schoolId) {
        log.info("Removing RFID card from student: {}", studentId);

        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        student.setRfidCardNumber(null);
        student.setRfidCardAssignedAt(null);

        Student updatedStudent = studentRepository.save(student);
        log.info("RFID card removed successfully from student: {}", studentId);

        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(studentId, schoolId);
        return mapToStudentResponse(updatedStudent, currentEnrollment.orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentByRfidCard(String rfidCardNumber) {
        Student student = studentRepository.findByRfidCardNumber(rfidCardNumber)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with RFID card: " + rfidCardNumber));

        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository.findCurrentEnrollmentByStudentId(student.getStudentId(), student.getSchoolId());
        return mapToStudentResponse(student, currentEnrollment.orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentSummaryResponse> getStudentsWithoutRfidCards(String schoolId) {
        List<Student> students = studentRepository.findBySchoolIdAndRfidCardNumberIsNull(schoolId);
        return students.stream()
                .map(this::mapToStudentSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentResponse> bulkUpdateStudents(String schoolId, List<StudentUpdateRequest> requests) {
        // Implementation for bulk update would go here
        throw new UnsupportedOperationException("Bulk update not implemented yet");
    }

    @Override
    public List<StudentEnrollmentResponse> bulkEnrollStudents(List<StudentEnrollmentRequest> requests) {
        // Implementation for bulk enrollment would go here
        throw new UnsupportedOperationException("Bulk enrollment not implemented yet");
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportSummary getStudentStatistics(String schoolId) {
        long totalStudents = studentRepository.countBySchoolIdAndStatus(schoolId, Student.Status.ACTIVE);
        long maleStudents = studentRepository.countBySchoolIdAndGender(schoolId, Student.Gender.MALE);
        long femaleStudents = studentRepository.countBySchoolIdAndGender(schoolId, Student.Gender.FEMALE);
        long activeStudents = studentRepository.countBySchoolIdAndStatus(schoolId, Student.Status.ACTIVE);
        long inactiveStudents = studentRepository.countBySchoolIdAndStatus(schoolId, Student.Status.INACTIVE);
        long studentsWithScholarship = studentRepository.countStudentsWithScholarship(schoolId);
        Double averageAge = studentRepository.getAverageAge(schoolId);
        long studentsWithRfidCard = studentRepository.countStudentsWithRfidCard(schoolId);

        return StudentReportSummary.builder()
                .totalStudents((int) totalStudents)
                .maleStudents((int) maleStudents)
                .femaleStudents((int) femaleStudents)
                .activeStudents((int) activeStudents)
                .inactiveStudents((int) inactiveStudents)
                .studentsWithScholarship((int) studentsWithScholarship)
                .averageAge(averageAge != null ? averageAge : 0.0)
                .studentsWithRfidCard((int) studentsWithRfidCard)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentReportSummary getStudentStatisticsByAcademicYear(String schoolId, Year academicYear) {
        // This would require additional repository methods for year-specific statistics
        return getStudentStatistics(schoolId); // Simplified for now
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAdmissionNumberAvailable(String admissionNumber, String schoolId) {
        return !studentRepository.existsBySchoolIdAndAdmissionNumber(schoolId, admissionNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isStudentCodeAvailable(String studentCode, String schoolId) {
        return !studentRepository.existsBySchoolIdAndStudentCode(schoolId, studentCode);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRfidCardAvailable(String rfidCardNumber) {
        return !studentRepository.existsByRfidCardNumber(rfidCardNumber);
    }

    @Override
    public StudentResponse transferStudent(String studentId, String fromSchoolId, String toSchoolId) {
        // Implementation for student transfer would go here
        throw new UnsupportedOperationException("Student transfer not implemented yet");
    }

    @Override
    public List<StudentEnrollmentResponse> promoteStudents(String schoolId, Year fromYear, Year toYear, List<String> studentIds) {
        // Implementation for student promotion would go here
        throw new UnsupportedOperationException("Student promotion not implemented yet");
    }

    // Helper Methods

    private String generateSalt() {
        return UUID.randomUUID().toString().substring(0, 16);
    }

    private List<Student> getFilteredStudents(String schoolId, StudentFilterRequest filterRequest) {
        // This would use the repository method to get filtered students
        // For now, return all active students
        return studentRepository.findBySchoolIdAndStatus(schoolId, Student.Status.ACTIVE);
    }

    private StudentReportResponse buildStudentReport(String reportType, String title, List<Student> students) {
        List<StudentResponse> studentResponses = students.stream()
                .map(student -> mapToStudentResponse(student, null))
                .collect(Collectors.toList());

        StudentReportSummary summary = generateReportSummary(students);

        return StudentReportResponse.builder()
                .reportType(reportType)
                .reportTitle(title)
                .generatedAt(LocalDateTime.now())
                .generatedBy("System")
                .students(studentResponses)
                .summary(summary)
                .build();
    }

    private StudentReportSummary generateReportSummary(List<Student> students) {
        int totalStudents = students.size();
        int maleStudents = (int) students.stream().filter(s -> s.getGender() == Student.Gender.MALE).count();
        int femaleStudents = (int) students.stream().filter(s -> s.getGender() == Student.Gender.FEMALE).count();
        int activeStudents = (int) students.stream().filter(s -> s.getStatus() == Student.Status.ACTIVE).count();
        int inactiveStudents = (int) students.stream().filter(s -> s.getStatus() != Student.Status.ACTIVE).count();
        int studentsWithScholarship = (int) students.stream().filter(s -> s.hasScholarship()).count();
        double averageAge = students.stream().mapToInt(Student::getAge).average().orElse(0.0);
        int studentsWithRfidCard = (int) students.stream().filter(Student::hasRfidCard).count();

        return StudentReportSummary.builder()
                .totalStudents(totalStudents)
                .maleStudents(maleStudents)
                .femaleStudents(femaleStudents)
                .activeStudents(activeStudents)
                .inactiveStudents(inactiveStudents)
                .studentsWithScholarship(studentsWithScholarship)
                .averageAge(averageAge)
                .studentsWithRfidCard(studentsWithRfidCard)
                .build();
    }

    private StudentResponse mapToStudentResponse(Student student, ClassEnrollment enrollment) {
        StudentResponse.StudentResponseBuilder builder = StudentResponse.builder()
                .studentId(student.getStudentId())
                .schoolId(student.getSchoolId())
                .userId(student.getUserId())
                .studentCode(student.getStudentCode())
                .admissionNumber(student.getAdmissionNumber())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .middleName(student.getMiddleName())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .age(student.getAge())
                .gender(student.getGender())
                .bloodGroup(student.getBloodGroup())
                .nationality(student.getNationality())
                .religion(student.getReligion())
                .casteCategory(student.getCasteCategory())
                .previousSchoolName(student.getPreviousSchoolName())
                .previousClass(student.getPreviousClass())
                .transferCertificateNumber(student.getTransferCertificateNumber())
                .admissionDate(student.getAdmissionDate())
                .academicYearAdmitted(student.getAcademicYearAdmitted())
                .guardianName(student.getGuardianName())
                .guardianRelation(student.getGuardianRelation())
                .guardianOccupation(student.getGuardianOccupation())
                .guardianPhone(student.getGuardianPhone())
                .guardianEmail(student.getGuardianEmail())
                .guardianAddressLine1(student.getGuardianAddressLine1())
                .guardianAddressLine2(student.getGuardianAddressLine2())
                .guardianCity(student.getGuardianCity())
                .guardianState(student.getGuardianState())
                .guardianPostalCode(student.getGuardianPostalCode())
                .guardianCountry(student.getGuardianCountry())
                .emergencyContactName(student.getEmergencyContactName())
                .emergencyContactPhone(student.getEmergencyContactPhone())
                .emergencyContactRelation(student.getEmergencyContactRelation())
                .medicalConditions(student.getMedicalConditions())
                .allergies(student.getAllergies())
                .medications(student.getMedications())
                .transportationMode(student.getTransportationMode())
                .busRouteId(student.getBusRouteId())
                .feeCategory(student.getFeeCategory())
                .scholarshipPercentage(student.getScholarshipPercentage() != null ? student.getScholarshipPercentage().doubleValue() : null)
                .hasScholarship(student.hasScholarship())
                .status(student.getStatus())
                .graduationDate(student.getGraduationDate())
                .leavingReason(student.getLeavingReason())
                .profileImageUrl(student.getProfileImageUrl())
                .rfidCardNumber(student.getRfidCardNumber())
                .hasRfidCard(student.hasRfidCard())
                .rfidCardAssignedAt(student.getRfidCardAssignedAt())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt());

        if (enrollment != null) {
            StudentEnrollmentResponse enrollmentResponse = mapToEnrollmentResponse(enrollment);
            builder.currentEnrollment(enrollmentResponse);
        }

        return builder.build();
    }

    private StudentSummaryResponse mapToStudentSummaryResponse(Student student) {
        // Get current enrollment
        Optional<ClassEnrollment> currentEnrollment = classEnrollmentRepository
                .findCurrentEnrollmentByStudentId(student.getStudentId(), student.getSchoolId());

        StudentSummaryResponse.StudentSummaryResponseBuilder builder = StudentSummaryResponse.builder()
                .studentId(student.getStudentId())
                .studentCode(student.getStudentCode())
                .admissionNumber(student.getAdmissionNumber())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .age(student.getAge())
                .gender(student.getGender())
                .status(student.getStatus())
                .guardianName(student.getGuardianName())
                .guardianPhone(student.getGuardianPhone())
                .profileImageUrl(student.getProfileImageUrl())
                .hasRfidCard(student.hasRfidCard());

        if (currentEnrollment.isPresent()) {
            ClassEnrollment enrollment = currentEnrollment.get();
            builder.rollNumber(enrollment.getRollNumber())
                   .currentAcademicYear(enrollment.getAcademicYear())
                   .currentClassName("Class") // Would need to fetch class name
                   .currentSectionName("Section"); // Would need to fetch section name
        }

        return builder.build();
    }

    private StudentEnrollmentResponse mapToEnrollmentResponse(ClassEnrollment enrollment) {
        return StudentEnrollmentResponse.builder()
                .enrollmentId(enrollment.getEnrollmentId())
                .studentId(enrollment.getStudentId())
                .classId(enrollment.getClassId())
                .className("Class Name") // Would need to fetch from class service
                .sectionName("Section Name") // Would need to fetch from section service
                .academicYear(enrollment.getAcademicYear())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .rollNumber(enrollment.getRollNumber())
                .status(enrollment.getStatus().toString())
                .createdAt(enrollment.getCreatedAt())
                .build();
    }
}
