package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "homeworks",
        indexes = {
                @Index(name = "idx_hw_school", columnList = "school_id"),
                @Index(name = "idx_hw_session", columnList = "session_id"),
                @Index(name = "idx_hw_class_section", columnList = "class_id,section_id"),
                @Index(name = "idx_hw_subject", columnList = "subject_id")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Homework {

    @Id
    @Column(name = "homework_id", length = 32, nullable = false, updatable = false)
    private String homeworkId;

    @Column(name = "school_id", length = 32, nullable = false)
    private String schoolId;

    @Column(name = "session_id", length = 32, nullable = false)
    private String sessionId; // FK to AcademicSession.sessionId (no physical constraint enforced here)

    @Column(name = "class_id", length = 32, nullable = false)
    private String classId;

    @Column(name = "section_id", length = 32, nullable = false)
    private String sectionId;

    @Column(name = "subject_id", length = 32, nullable = false)
    private String subjectId;

    @Column(name = "teacher_id", length = 32, nullable = false)
    private String teacherId;

    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.ASSIGNED;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Status { ASSIGNED, CLOSED }

    @PrePersist
    private void ensureId() {
        if (this.homeworkId == null || this.homeworkId.isEmpty()) {
            this.homeworkId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


