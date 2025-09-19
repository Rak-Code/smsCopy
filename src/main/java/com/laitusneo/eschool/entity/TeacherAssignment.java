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
@Table(name = "teacher_assignments",
        indexes = {
                @Index(name = "idx_ta_school", columnList = "school_id"),
                @Index(name = "idx_ta_session", columnList = "session_id"),
                @Index(name = "idx_ta_teacher", columnList = "teacher_id"),
                @Index(name = "idx_ta_class", columnList = "class_id"),
                @Index(name = "idx_ta_section", columnList = "section_id"),
                @Index(name = "idx_ta_subject", columnList = "subject_id")
        }
)
public class TeacherAssignment {

    @Id
    @Column(name = "assignment_id", updatable = false, nullable = false, length = 32)
    private String assignmentId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ta_school"))
    private School school;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ta_session"))
    private AcademicSession academicSession;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ta_class"))
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id",
            foreignKey = @ForeignKey(name = "fk_ta_section"))
    private ClassSection section; // optional; null means for whole class

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ta_subject"))
    private ClassSubject subject;

    @NotBlank
    @Size(max = 32)
    @Column(name = "teacher_id", nullable = false, length = 32)
    private String teacherId; // placeholder reference to Teachers module/User with role TEACHER

    @Builder.Default
    @Column(name = "primary_teacher", nullable = false)
    private Boolean primaryTeacher = true; // co-teaching support

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate; // null means active

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    private void ensureId() {
        if (this.assignmentId == null || this.assignmentId.isEmpty()) {
            this.assignmentId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


