package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "student_session_transfers",
        indexes = {
                @Index(name = "idx_sst_school", columnList = "school_id"),
                @Index(name = "idx_sst_student", columnList = "student_id"),
                @Index(name = "idx_sst_from_to", columnList = "from_session_id,to_session_id")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentSessionTransfer {

    @Id
    @Column(name = "transfer_id", length = 32, nullable = false, updatable = false)
    private String transferId;

    @Column(name = "school_id", length = 32, nullable = false)
    private String schoolId;

    @Column(name = "student_id", length = 32, nullable = false)
    private String studentId;

    @Column(name = "from_session_id", length = 32, nullable = false)
    private String fromSessionId;

    @Column(name = "to_session_id", length = 32, nullable = false)
    private String toSessionId;

    @Column(name = "from_class_id", length = 32)
    private String fromClassId;

    @Column(name = "from_section_id", length = 32)
    private String fromSectionId;

    @Column(name = "to_class_id", length = 32)
    private String toClassId;

    @Column(name = "to_section_id", length = 32)
    private String toSectionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private Type type; // PROMOTION, REPEATER, TRANSFER

    @Column(name = "remarks", columnDefinition = "text")
    private String remarks;

    @Column(name = "performed_by", length = 32, nullable = false)
    private String performedBy; // userId of admin/teacher

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Type { PROMOTION, REPEATER, TRANSFER }

    @PrePersist
    private void ensureId() {
        if (this.transferId == null || this.transferId.isEmpty()) {
            this.transferId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


