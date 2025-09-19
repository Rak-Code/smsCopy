package com.laitusneo.eschool.dto.student;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.laitusneo.eschool.entity.Student;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

public class StudentDtos {

    // ==================== REQUEST DTOs ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentRegistrationRequest {

        @NotBlank(message = "School ID is required")
        private String schoolId;

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        private String username;

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters long")
        private String password;

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        private String firstName;

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        private String lastName;

        @Size(max = 100, message = "Middle name must not exceed 100 characters")
        private String middleName;

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;

        @NotNull(message = "Gender is required")
        private Student.Gender gender;

        private Student.BloodGroup bloodGroup;

        @Size(max = 100, message = "Nationality must not exceed 100 characters")
        private String nationality;

        @Size(max = 100, message = "Religion must not exceed 100 characters")
        private String religion;

        private Student.CasteCategory casteCategory;

        @Size(max = 50, message = "Admission number must not exceed 50 characters")
        private String admissionNumber;

        @NotNull(message = "Admission date is required")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate admissionDate;

        @NotNull(message = "Academic year is required")
        private Year academicYearAdmitted;

        // Previous School Information
        @Size(max = 255, message = "Previous school name must not exceed 255 characters")
        private String previousSchoolName;

        @Size(max = 50, message = "Previous class must not exceed 50 characters")
        private String previousClass;

        @Size(max = 100, message = "Transfer certificate number must not exceed 100 characters")
        private String transferCertificateNumber;

        // Guardian Information
        @NotBlank(message = "Guardian name is required")
        @Size(max = 100, message = "Guardian name must not exceed 100 characters")
        private String guardianName;

        @NotNull(message = "Guardian relation is required")
        private Student.GuardianRelation guardianRelation;

        @Size(max = 100, message = "Guardian occupation must not exceed 100 characters")
        private String guardianOccupation;

        @NotBlank(message = "Guardian phone is required")
        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid phone number")
        private String guardianPhone;

        @Email(message = "Please provide a valid guardian email address")
        private String guardianEmail;

        // Guardian Address
        @Size(max = 255, message = "Guardian address line 1 must not exceed 255 characters")
        private String guardianAddressLine1;

        @Size(max = 255, message = "Guardian address line 2 must not exceed 255 characters")
        private String guardianAddressLine2;

        @Size(max = 100, message = "Guardian city must not exceed 100 characters")
        private String guardianCity;

        @Size(max = 100, message = "Guardian state must not exceed 100 characters")
        private String guardianState;

        @Size(max = 20, message = "Guardian postal code must not exceed 20 characters")
        private String guardianPostalCode;

        @Size(max = 2, message = "Guardian country code must not exceed 2 characters")
        private String guardianCountry;

        // Emergency Contact
        @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
        private String emergencyContactName;

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid emergency contact phone number")
        private String emergencyContactPhone;

        @Size(max = 50, message = "Emergency contact relation must not exceed 50 characters")
        private String emergencyContactRelation;

        // Medical Information
        private String medicalConditions;
        private String allergies;
        private String medications;

        // Transportation and Other Details
        private Student.TransportationMode transportationMode;
        private String busRouteId;
        private String feeCategory;

        @DecimalMin(value = "0.0", message = "Scholarship percentage must be non-negative")
        @DecimalMax(value = "100.0", message = "Scholarship percentage must not exceed 100")
        private Double scholarshipPercentage;

        private String profileImageUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentUpdateRequest {

        @Size(max = 100, message = "First name must not exceed 100 characters")
        private String firstName;

        @Size(max = 100, message = "Last name must not exceed 100 characters")
        private String lastName;

        @Size(max = 100, message = "Middle name must not exceed 100 characters")
        private String middleName;

        @Past(message = "Date of birth must be in the past")
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;

        private Student.Gender gender;
        private Student.BloodGroup bloodGroup;

        @Size(max = 100, message = "Nationality must not exceed 100 characters")
        private String nationality;

        @Size(max = 100, message = "Religion must not exceed 100 characters")
        private String religion;

        private Student.CasteCategory casteCategory;

        // Guardian Information
        @Size(max = 100, message = "Guardian name must not exceed 100 characters")
        private String guardianName;

        private Student.GuardianRelation guardianRelation;

        @Size(max = 100, message = "Guardian occupation must not exceed 100 characters")
        private String guardianOccupation;

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid phone number")
        private String guardianPhone;

        @Email(message = "Please provide a valid guardian email address")
        private String guardianEmail;

        // Guardian Address
        @Size(max = 255, message = "Guardian address line 1 must not exceed 255 characters")
        private String guardianAddressLine1;

        @Size(max = 255, message = "Guardian address line 2 must not exceed 255 characters")
        private String guardianAddressLine2;

        @Size(max = 100, message = "Guardian city must not exceed 100 characters")
        private String guardianCity;

        @Size(max = 100, message = "Guardian state must not exceed 100 characters")
        private String guardianState;

        @Size(max = 20, message = "Guardian postal code must not exceed 20 characters")
        private String guardianPostalCode;

        @Size(max = 2, message = "Guardian country code must not exceed 2 characters")
        private String guardianCountry;

        // Emergency Contact
        @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
        private String emergencyContactName;

        @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid emergency contact phone number")
        private String emergencyContactPhone;

        @Size(max = 50, message = "Emergency contact relation must not exceed 50 characters")
        private String emergencyContactRelation;

        // Medical Information
        private String medicalConditions;
        private String allergies;
        private String medications;

        // Transportation and Other Details
        private Student.TransportationMode transportationMode;
        private String busRouteId;
        private String feeCategory;

        @DecimalMin(value = "0.0", message = "Scholarship percentage must be non-negative")
        @DecimalMax(value = "100.0", message = "Scholarship percentage must not exceed 100")
        private Double scholarshipPercentage;

        private Student.Status status;
        private String profileImageUrl;

        // RFID Card
        private String rfidCardNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentEnrollmentRequest {

        @NotBlank(message = "Student ID is required")
        private String studentId;

        @NotBlank(message = "Class ID is required")
        private String classId;

        @NotNull(message = "Academic year is required")
        private Year academicYear;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate enrollmentDate;

        @Size(max = 20, message = "Roll number must not exceed 20 characters")
        private String rollNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentFilterRequest {

        private String schoolId;
        private String classId;
        private String sectionId;
        private Year academicYear;
        private Student.Gender gender;
        private Student.Status status;
        private String religion;
        private String guardianCity; // Village-wise filter
        private Student.CasteCategory casteCategory;
        private String feeCategory;
        private Boolean hasScholarship;
        private Student.TransportationMode transportationMode;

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
        private String sortBy = "firstName";
        @Builder.Default
        private String sortDirection = "ASC";

        // Search
        private String searchTerm; // Search in name, admission number, student code
    }

    // ==================== RESPONSE DTOs ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentResponse {

        private String studentId;
        private String schoolId;
        private String userId;
        private String studentCode;
        private String admissionNumber;
        private String firstName;
        private String lastName;
        private String middleName;
        private String fullName;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;

        private Integer age;
        private Student.Gender gender;
        private Student.BloodGroup bloodGroup;
        private String nationality;
        private String religion;
        private Student.CasteCategory casteCategory;

        private String previousSchoolName;
        private String previousClass;
        private String transferCertificateNumber;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate admissionDate;

        private Year academicYearAdmitted;

        // Guardian Information
        private String guardianName;
        private Student.GuardianRelation guardianRelation;
        private String guardianOccupation;
        private String guardianPhone;
        private String guardianEmail;

        // Guardian Address
        private String guardianAddressLine1;
        private String guardianAddressLine2;
        private String guardianCity;
        private String guardianState;
        private String guardianPostalCode;
        private String guardianCountry;

        // Emergency Contact
        private String emergencyContactName;
        private String emergencyContactPhone;
        private String emergencyContactRelation;

        // Medical Information
        private String medicalConditions;
        private String allergies;
        private String medications;

        // Transportation and Other Details
        private Student.TransportationMode transportationMode;
        private String busRouteId;
        private String feeCategory;
        private Double scholarshipPercentage;
        private Boolean hasScholarship;

        private Student.Status status;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate graduationDate;

        private String leavingReason;
        private String profileImageUrl;

        // RFID Card
        private String rfidCardNumber;
        private Boolean hasRfidCard;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime rfidCardAssignedAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updatedAt;

        // Current Enrollment (if any)
        private StudentEnrollmentResponse currentEnrollment;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentSummaryResponse {

        private String studentId;
        private String studentCode;
        private String admissionNumber;
        private String fullName;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate dateOfBirth;

        private Integer age;
        private Student.Gender gender;
        private Student.Status status;
        private String guardianName;
        private String guardianPhone;
        private String profileImageUrl;
        private Boolean hasRfidCard;

        // Current Class Information
        private String currentClassName;
        private String currentSectionName;
        private String rollNumber;
        private Year currentAcademicYear;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentEnrollmentResponse {

        private String enrollmentId;
        private String studentId;
        private String classId;
        private String className;
        private String sectionName;
        private Year academicYear;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate enrollmentDate;

        private String rollNumber;
        private String status;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentListResponse {

        private List<StudentSummaryResponse> students;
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
    public static class StudentReportResponse {

        private String reportType;
        private String reportTitle;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime generatedAt;

        private String generatedBy;
        private StudentFilterRequest filters;
        private List<StudentResponse> students;
        private StudentReportSummary summary;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class StudentReportSummary {

        private Integer totalStudents;
        private Integer maleStudents;
        private Integer femaleStudents;
        private Integer activeStudents;
        private Integer inactiveStudents;
        private Integer studentsWithScholarship;
        private Double averageAge;
        private Integer studentsWithRfidCard;
    }
}
