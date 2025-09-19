package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "homework_submissions",
        indexes = {
                @Index(name = "idx_hw_sub_school", columnList = "school_id"),
                @Index(name = "idx_hw_sub_homework", columnList = "homework_id"),
                @Index(name = "idx_hw_sub_student", columnList = "student_id")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeworkSubmission {

    @Id
    @Column(name = "submission_id", length = 32, nullable = false, updatable = false)
    private String submissionId;

    @Column(name = "school_id", length = 32, nullable = false)
    private String schoolId;

    @Column(name = "homework_id", length = 32, nullable = false)
    private String homeworkId; // reference to Homework.homeworkId

    @Column(name = "student_id", length = 32, nullable = false)
    private String studentId;

    @Column(name = "attachment_url", length = 512)
    private String attachmentUrl; // store object storage/public URL

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.SUBMITTED;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    @Column(name = "graded_by", length = 32)
    private String gradedBy; // teacherId

    @Column(name = "grade", length = 32)
    private String grade; // textual or coded grade

    @Column(name = "feedback", columnDefinition = "text")
    private String feedback;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Status { SUBMITTED, LATE, REVIEWED, REJECTED }

    @PrePersist
    private void ensureId() {
        if (this.submissionId == null || this.submissionId.isEmpty()) {
            this.submissionId = UUID.randomUUID().toString().replace("-", "");
        }
        if (this.submittedAt == null) {
            this.submittedAt = LocalDateTime.now();
        }
    }
}


