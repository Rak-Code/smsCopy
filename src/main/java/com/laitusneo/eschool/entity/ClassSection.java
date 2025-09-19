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
@Table(name = "class_sections",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_section_per_class_session", columnNames = {"school_id", "session_id", "class_id", "code"})
        },
        indexes = {
                @Index(name = "idx_section_school", columnList = "school_id"),
                @Index(name = "idx_section_session", columnList = "session_id"),
                @Index(name = "idx_section_class", columnList = "class_id")
        }
)
public class ClassSection {

    @Id
    @Column(name = "section_id", updatable = false, nullable = false, length = 32)
    private String sectionId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_section_school"))
    private School school;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_section_session"))
    private AcademicSession academicSession;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_section_class"))
    private SchoolClass schoolClass;

    @NotBlank
    @Size(max = 10)
    @Column(name = "code", nullable = false, length = 10)
    private String code; // e.g., "A", "B"

    @Size(max = 100)
    @Column(name = "name", length = 100)
    private String name; // optional display name

    @Min(1)
    @Max(200)
    @Column(name = "capacity")
    private Integer capacity;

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
        if (this.sectionId == null || this.sectionId.isEmpty()) {
            this.sectionId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


