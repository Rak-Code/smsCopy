package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "academic_sessions",
        indexes = {
                @Index(name = "idx_ac_session_school", columnList = "school_id"),
                @Index(name = "idx_ac_session_code", columnList = "session_code", unique = true)
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicSession {

    @Id
    @Column(name = "session_id", length = 32, nullable = false, updatable = false)
    private String sessionId;

    @Column(name = "school_id", length = 32, nullable = false)
    private String schoolId;

    @Column(name = "session_code", length = 64, nullable = false, unique = true)
    private String sessionCode; // e.g., 2025-26

    @Column(name = "name", length = 128, nullable = false)
    private String name; // human readable label

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Status { ACTIVE, ARCHIVED }

    @PrePersist
    private void ensureId() {
        if (this.sessionId == null || this.sessionId.isEmpty()) {
            this.sessionId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


