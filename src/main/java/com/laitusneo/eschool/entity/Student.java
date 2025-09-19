package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "students")
public class Student {

    @Id
    @Column(name = "student_id", updatable = false, nullable = false, length = 32)
    private String studentId;

    @NotBlank(message = "School ID is required")
    @Column(name = "school_id", nullable = false, length = 32)
    private String schoolId;

    @NotBlank(message = "User ID is required")
    @Column(name = "user_id", nullable = false, unique = true, length = 32)
    private String userId;

    @Column(name = "student_code", nullable = false, length = 20)
    private String studentCode;

    @Column(name = "admission_number", unique = true, length = 50)
    private String admissionNumber;

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Size(max = 100, message = "Middle name must not exceed 100 characters")
    @Column(name = "middle_name", length = 100)
    private String middleName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group")
    private BloodGroup bloodGroup;

    @Size(max = 100, message = "Nationality must not exceed 100 characters")
    @Column(name = "nationality", length = 100)
    private String nationality;

    @Size(max = 100, message = "Religion must not exceed 100 characters")
    @Column(name = "religion", length = 100)
    private String religion;

    @Enumerated(EnumType.STRING)
    @Column(name = "caste_category")
    private CasteCategory casteCategory;

    @Size(max = 255, message = "Previous school name must not exceed 255 characters")
    @Column(name = "previous_school_name", length = 255)
    private String previousSchoolName;

    @Size(max = 50, message = "Previous class must not exceed 50 characters")
    @Column(name = "previous_class", length = 50)
    private String previousClass;

    @Size(max = 100, message = "Transfer certificate number must not exceed 100 characters")
    @Column(name = "transfer_certificate_number", length = 100)
    private String transferCertificateNumber;

    @NotNull(message = "Admission date is required")
    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @NotNull(message = "Academic year admitted is required")
    @Column(name = "academic_year_admitted", nullable = false)
    private Year academicYearAdmitted;

    // Guardian Information
    @NotBlank(message = "Guardian name is required")
    @Size(max = 100, message = "Guardian name must not exceed 100 characters")
    @Column(name = "guardian_name", nullable = false, length = 100)
    private String guardianName;

    @NotNull(message = "Guardian relation is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "guardian_relation", nullable = false)
    private GuardianRelation guardianRelation;

    @Size(max = 100, message = "Guardian occupation must not exceed 100 characters")
    @Column(name = "guardian_occupation", length = 100)
    private String guardianOccupation;

    @NotBlank(message = "Guardian phone is required")
    @Size(max = 20, message = "Guardian phone must not exceed 20 characters")
    @Column(name = "guardian_phone", nullable = false, length = 20)
    private String guardianPhone;

    @Email(message = "Please provide a valid guardian email address")
    @Size(max = 255, message = "Guardian email must not exceed 255 characters")
    @Column(name = "guardian_email", length = 255)
    private String guardianEmail;

    // Guardian Address
    @Size(max = 255, message = "Guardian address line 1 must not exceed 255 characters")
    @Column(name = "guardian_address_line1", length = 255)
    private String guardianAddressLine1;

    @Size(max = 255, message = "Guardian address line 2 must not exceed 255 characters")
    @Column(name = "guardian_address_line2", length = 255)
    private String guardianAddressLine2;

    @Size(max = 100, message = "Guardian city must not exceed 100 characters")
    @Column(name = "guardian_city", length = 100)
    private String guardianCity;

    @Size(max = 100, message = "Guardian state must not exceed 100 characters")
    @Column(name = "guardian_state", length = 100)
    private String guardianState;

    @Size(max = 20, message = "Guardian postal code must not exceed 20 characters")
    @Column(name = "guardian_postal_code", length = 20)
    private String guardianPostalCode;

    @Size(max = 2, message = "Guardian country code must not exceed 2 characters")
    @Builder.Default
    @Column(name = "guardian_country", length = 2)
    private String guardianCountry = "US";

    // Emergency Contact
    @Size(max = 100, message = "Emergency contact name must not exceed 100 characters")
    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContactName;

    @Size(max = 20, message = "Emergency contact phone must not exceed 20 characters")
    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Size(max = 50, message = "Emergency contact relation must not exceed 50 characters")
    @Column(name = "emergency_contact_relation", length = 50)
    private String emergencyContactRelation;

    // Medical Information
    @Column(name = "medical_conditions", columnDefinition = "TEXT")
    private String medicalConditions;

    @Column(name = "allergies", columnDefinition = "TEXT")
    private String allergies;

    @Column(name = "medications", columnDefinition = "TEXT")
    private String medications;

    // Transportation and Other Details
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "transportation_mode")
    private TransportationMode transportationMode = TransportationMode.PRIVATE;

    @Column(name = "bus_route_id", length = 32)
    private String busRouteId;

    @Builder.Default
    @Size(max = 50, message = "Fee category must not exceed 50 characters")
    @Column(name = "fee_category", length = 50)
    private String feeCategory = "REGULAR";

    @Builder.Default
    @DecimalMin(value = "0.0", message = "Scholarship percentage must be non-negative")
    @DecimalMax(value = "100.0", message = "Scholarship percentage must not exceed 100")
    @Column(name = "scholarship_percentage", precision = 5, scale = 2)
    private BigDecimal scholarshipPercentage = BigDecimal.ZERO;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.ACTIVE;

    @Column(name = "graduation_date")
    private LocalDate graduationDate;

    @Size(max = 255, message = "Leaving reason must not exceed 255 characters")
    @Column(name = "leaving_reason", length = 255)
    private String leavingReason;

    @Size(max = 500, message = "Profile image URL must not exceed 500 characters")
    @Column(name = "profile_image_url", length = 500)
    private String profileImageUrl;

    // RFID Card for attendance automation
    @Column(name = "rfid_card_number", length = 50)
    private String rfidCardNumber;

    @Column(name = "rfid_card_assigned_at")
    private LocalDateTime rfidCardAssignedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Enums
    public enum Gender {
        MALE, FEMALE, OTHER
    }

    public enum BloodGroup {
        A_POSITIVE("A+"), A_NEGATIVE("A-"), 
        B_POSITIVE("B+"), B_NEGATIVE("B-"), 
        AB_POSITIVE("AB+"), AB_NEGATIVE("AB-"), 
        O_POSITIVE("O+"), O_NEGATIVE("O-");

        private final String displayName;

        BloodGroup(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum CasteCategory {
        GENERAL, OBC, SC, ST, OTHER
    }

    public enum GuardianRelation {
        FATHER, MOTHER, GRANDFATHER, GRANDMOTHER, UNCLE, AUNT, GUARDIAN
    }

    public enum TransportationMode {
        SCHOOL_BUS, PRIVATE, WALKING, PUBLIC_TRANSPORT
    }

    public enum Status {
        ACTIVE, INACTIVE, GRADUATED, TRANSFERRED, DROPPED
    }

    @PrePersist
    private void ensureId() {
        if (this.studentId == null || this.studentId.isEmpty()) {
            // Generate 32-char UUID without dashes to match varchar(32)
            this.studentId = UUID.randomUUID().toString().replace("-", "");
        }
        // Ensure academic year matches admission date year
        if (this.admissionDate != null && this.academicYearAdmitted == null) {
            this.academicYearAdmitted = Year.from(this.admissionDate);
        }
    }

    // Convenience methods
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        if (firstName != null) {
            fullName.append(firstName);
        }
        if (middleName != null && !middleName.trim().isEmpty()) {
            if (fullName.length() > 0) fullName.append(" ");
            fullName.append(middleName);
        }
        if (lastName != null) {
            if (fullName.length() > 0) fullName.append(" ");
            fullName.append(lastName);
        }
        return fullName.toString();
    }

    public boolean isActive() {
        return Status.ACTIVE.equals(this.status);
    }

    public boolean hasRfidCard() {
        return rfidCardNumber != null && !rfidCardNumber.trim().isEmpty();
    }

    public int getAge() {
        if (dateOfBirth != null) {
            return LocalDate.now().getYear() - dateOfBirth.getYear();
        }
        return 0;
    }

    public boolean hasScholarship() {
        return scholarshipPercentage != null && scholarshipPercentage.compareTo(BigDecimal.ZERO) > 0;
    }
}
