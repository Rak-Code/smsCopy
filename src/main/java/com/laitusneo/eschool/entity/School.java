package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
// ... existing code ...
import java.time.LocalDateTime;
import java.time.Year;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "schools")
public class School {

    @Id
    // Removed @GeneratedValue to avoid 36-char UUIDs; DB column is varchar(32)
    @Column(name = "school_id", updatable = false, nullable = false, length = 32)
    private String schoolId;

    @NotBlank(message = "School code is required")
    @Size(max = 20, message = "School code must not exceed 20 characters")
    @Column(name = "school_code", nullable = false, unique = true, length = 20)
    private String schoolCode;

    @NotBlank(message = "School name is required")
    @Size(max = 255, message = "School name must not exceed 255 characters")
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "short_name", length = 50)
    private String shortName;

    @Column(name = "address_line1", length = 255)
    private String addressLine1;

    @Column(name = "address_line2", length = 255)
    private String addressLine2;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @NotBlank(message = "Country is required")
    @Size(max = 2, message = "Country code must not exceed 2 characters")
    @Builder.Default
    @Column(name = "country", length = 2, nullable = false)
    private String country = "US";

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "alternate_phone", length = 20)
    private String alternatePhone;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "established_year", columnDefinition = "YEAR")
    private Year establishedYear;

    @NotNull(message = "School type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "school_type", nullable = false, columnDefinition = "enum('PUBLIC','PRIVATE','INTERNATIONAL','CHARTER')")
    private SchoolType schoolType;

    @Column(name = "registration_number", length = 100)
    private String registrationNumber;

    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Builder.Default
    @Column(name = "onboarding_completed")
    private Boolean onboardingCompleted = false;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "enum('ACTIVE','INACTIVE','SUSPENDED') default 'ACTIVE'")
    private Status status = Status.ACTIVE;

    @Builder.Default
    @Column(name = "timezone", length = 50)
    private String timezone = "UTC";

    @Builder.Default
    @Column(name = "academic_year_start_month", columnDefinition = "TINYINT UNSIGNED")
    private Integer academicYearStartMonth = 8;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum SchoolType {
        PUBLIC,
        PRIVATE,
        INTERNATIONAL,
        CHARTER
    }

    public enum Status {
        ACTIVE,
        INACTIVE,
        SUSPENDED
    }

    @PrePersist
    private void ensureId() {
        if (this.schoolId == null || this.schoolId.isEmpty()) {
            // Generate 32-char UUID without dashes to match varchar(32)
            this.schoolId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}