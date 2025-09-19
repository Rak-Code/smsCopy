package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "timetable_entries",
        indexes = {
                @Index(name = "idx_tt_school", columnList = "school_id"),
                @Index(name = "idx_tt_session", columnList = "session_id"),
                @Index(name = "idx_tt_class", columnList = "class_id"),
                @Index(name = "idx_tt_section", columnList = "section_id"),
                @Index(name = "idx_tt_teacher", columnList = "teacher_id")
        }
)
public class TimetableEntry {

    @Id
    @Column(name = "timetable_id", updatable = false, nullable = false, length = 32)
    private String timetableId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_tt_school"))
    private School school;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_tt_session"))
    private AcademicSession academicSession;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_tt_class"))
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id",
            foreignKey = @ForeignKey(name = "fk_tt_section"))
    private ClassSection section; // optional

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_tt_subject"))
    private ClassSubject subject;

    @NotBlank
    @Size(max = 32)
    @Column(name = "teacher_id", nullable = false, length = 32)
    private String teacherId; // placeholder ref

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;

    @Min(1)
    @Max(12)
    @Column(name = "period_number")
    private Integer periodNumber; // optional if time-range used

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Size(max = 50)
    @Column(name = "room", length = 50)
    private String room;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    private void ensureId() {
        if (this.timetableId == null || this.timetableId.isEmpty()) {
            this.timetableId = UUID.randomUUID().toString().replace("-", "");
        }
    }
}


