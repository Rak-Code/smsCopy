package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "class_subjects",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_subject_per_class_session", columnNames = {"school_id", "session_id", "class_id", "name"})
        },
        indexes = {
                @Index(name = "idx_subject_school", columnList = "school_id"),
                @Index(name = "idx_subject_session", columnList = "session_id"),
                @Index(name = "idx_subject_class", columnList = "class_id"),
                @Index(name = "idx_subject_section", columnList = "section_id")
        }
)
public class ClassSubject {

    @Id
    @Column(name = "subject_id", updatable = false, nullable = false, length = 32)
    private String subjectId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_school"))
    private School school;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_session"))
    private AcademicSession academicSession;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_class"))
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id",
            foreignKey = @ForeignKey(name = "fk_subject_section"))
    private ClassSection section; // optional; null means subject applies to entire class

    @NotBlank
    @Size(max = 150)
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Size(max = 50)
    @Column(name = "code", length = 50)
    private String code;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, columnDefinition = "enum('CORE','ELECTIVE') default 'CORE'")
    private SubjectType type = SubjectType.CORE;

    @Column(name = "credits")
    private Integer credits;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum SubjectType {
        CORE,
        ELECTIVE
    }

    @PrePersist
    private void ensureId() {
        if (this.subjectId == null || this.subjectId.isEmpty()) {
            this.subjectId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


