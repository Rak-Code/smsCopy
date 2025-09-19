package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "class_enrollments")
public class ClassEnrollment {

    @Id
    @Column(name = "enrollment_id", updatable = false, nullable = false, length = 32)
    private String enrollmentId;

    @NotBlank(message = "School ID is required")
    @Column(name = "school_id", nullable = false, length = 32)
    private String schoolId;

    @NotBlank(message = "Student ID is required")
    @Column(name = "student_id", nullable = false, length = 32)
    private String studentId;

    @NotBlank(message = "Class ID is required")
    @Column(name = "class_id", nullable = false, length = 32)
    private String classId;

    @NotNull(message = "Academic year is required")
    @Column(name = "academic_year", nullable = false)
    private Year academicYear;

    @NotNull(message = "Enrollment date is required")
    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.ENROLLED;

    @Size(max = 20, message = "Roll number must not exceed 20 characters")
    @Column(name = "roll_number", length = 20)
    private String rollNumber;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Enums
    public enum Status {
        ENROLLED, DROPPED, TRANSFERRED, COMPLETED
    }

    @PrePersist
    private void ensureId() {
        if (this.enrollmentId == null || this.enrollmentId.isEmpty()) {
            // Generate 32-char UUID without dashes to match varchar(32)
            this.enrollmentId = UUID.randomUUID().toString().replace("-", "");
        }
    }

    // Convenience methods
    public boolean isActive() {
        return Status.ENROLLED.equals(this.status);
    }

    public boolean isCompleted() {
        return Status.COMPLETED.equals(this.status);
    }
}
