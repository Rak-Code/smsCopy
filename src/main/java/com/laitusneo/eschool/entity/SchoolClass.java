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
@Table(name = "school_classes",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_class_school_session_name", columnNames = {"school_id", "session_id", "name"})
        },
        indexes = {
                @Index(name = "idx_class_school", columnList = "school_id"),
                @Index(name = "idx_class_session", columnList = "session_id")
        }
)
public class SchoolClass {

    @Id
    @Column(name = "class_id", updatable = false, nullable = false, length = 32)
    private String classId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_school"))
    private School school;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_class_session"))
    private AcademicSession academicSession;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name; // e.g., "Class 1", "Grade 5"

    @Size(max = 20)
    @Column(name = "code", length = 20)
    private String code; // optional internal code

    @Min(1)
    @Max(200)
    @Column(name = "capacity")
    private Integer capacity;

    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "enum('ACTIVE','INACTIVE') default 'ACTIVE'")
    private Status status = Status.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Status {
        ACTIVE,
        INACTIVE
    }

    @PrePersist
    private void ensureId() {
        if (this.classId == null || this.classId.isEmpty()) {
            this.classId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


