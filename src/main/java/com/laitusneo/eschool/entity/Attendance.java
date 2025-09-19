package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "attendance")
public class Attendance {

    @Id
    @Column(name = "attendance_id", updatable = false, nullable = false, length = 32)
    private String attendanceId;

    @NotBlank(message = "School ID is required")
    @Column(name = "school_id", nullable = false, length = 32)
    private String schoolId;

    @NotBlank(message = "Student ID is required")
    @Column(name = "student_id", nullable = false, length = 32)
    private String studentId;

    @NotBlank(message = "Class ID is required")
    @Column(name = "class_id", nullable = false, length = 32)
    private String classId;

    @NotNull(message = "Attendance date is required")
    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @NotNull(message = "Attendance status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @NotBlank(message = "Marked by is required")
    @Column(name = "marked_by", nullable = false, length = 32)
    private String markedBy; // staff_id who marked the attendance

    @Builder.Default
    @Column(name = "marked_at")
    private LocalDateTime markedAt = LocalDateTime.now();

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Enums
    public enum Status {
        PRESENT, ABSENT, LATE, HALF_DAY, EXCUSED
    }

    @PrePersist
    private void ensureId() {
        if (this.attendanceId == null || this.attendanceId.isEmpty()) {
            // Generate 32-char UUID without dashes to match varchar(32)
            this.attendanceId = UUID.randomUUID().toString().replace("-", "");
        }
        if (this.markedAt == null) {
            this.markedAt = LocalDateTime.now();
        }
    }

    // Convenience methods
    public boolean isPresent() {
        return Status.PRESENT.equals(this.status) || Status.LATE.equals(this.status);
    }

    public boolean isAbsent() {
        return Status.ABSENT.equals(this.status);
    }

    public boolean isExcused() {
        return Status.EXCUSED.equals(this.status);
    }

    public boolean isLate() {
        return Status.LATE.equals(this.status);
    }

    public boolean isHalfDay() {
        return Status.HALF_DAY.equals(this.status);
    }
}
