package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "calendar_events",
        indexes = {
                @Index(name = "idx_calendar_school", columnList = "school_id"),
                @Index(name = "idx_calendar_session", columnList = "session_id"),
                @Index(name = "idx_calendar_type", columnList = "event_type"),
                @Index(name = "idx_calendar_audience", columnList = "audience_type"),
                @Index(name = "idx_calendar_dates", columnList = "start_date, end_date")
        })
public class CalendarEvent {

    @Id
    @Column(name = "event_id", length = 32, nullable = false, updatable = false)
    private String eventId;

    @NotBlank(message = "School ID is required")
    @Column(name = "school_id", length = 32, nullable = false)
    private String schoolId;

    @Column(name = "session_id", length = 32)
    private String sessionId; // Optional - for session-specific events

    @NotBlank(message = "Event title is required")
    @Size(max = 255, message = "Event title must not exceed 255 characters")
    @Column(name = "title", nullable = false)
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Event type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, columnDefinition = "enum('HOLIDAY','EVENT','MEETING')")
    private EventType eventType;

    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate; // Optional - for multi-day events

    @Column(name = "start_time")
    private LocalTime startTime; // Optional - for specific time events

    @Column(name = "end_time")
    private LocalTime endTime; // Optional - for specific time events

    @Builder.Default
    @Column(name = "is_all_day")
    private Boolean isAllDay = true;

    @NotNull(message = "Audience type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "audience_type", nullable = false, columnDefinition = "enum('SCHOOL_WIDE','CLASS_SPECIFIC','TEACHER_SPECIFIC','STUDENT_SPECIFIC')")
    private AudienceType audienceType;

    @Column(name = "target_class_id", length = 32)
    private String targetClassId; // For class-specific events

    @Column(name = "target_teacher_id", length = 32)
    private String targetTeacherId; // For teacher-specific events

    @Column(name = "target_student_id", length = 32)
    private String targetStudentId; // For student-specific events

    @Column(name = "location", length = 255)
    private String location; // Optional - for meetings/events

    @Column(name = "organizer_name", length = 255)
    private String organizerName; // Optional - who is organizing

    @Column(name = "organizer_contact", length = 255)
    private String organizerContact; // Optional - contact info

    @Column(name = "reminder_minutes")
    private Integer reminderMinutes; // Optional - reminder in minutes before event

    @Column(name = "recurrence_pattern", length = 50)
    private String recurrencePattern; // Optional - for recurring events (e.g., "WEEKLY", "MONTHLY")

    @Column(name = "recurrence_end_date")
    private LocalDate recurrenceEndDate; // Optional - when recurrence ends

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "enum('ACTIVE','CANCELLED','COMPLETED') default 'ACTIVE'")
    private Status status = Status.ACTIVE;

    @Column(name = "created_by", length = 32, nullable = false)
    private String createdBy; // User ID who created the event

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum EventType {
        HOLIDAY,
        EVENT,
        MEETING
    }

    public enum AudienceType {
        SCHOOL_WIDE,
        CLASS_SPECIFIC,
        TEACHER_SPECIFIC,
        STUDENT_SPECIFIC
    }

    public enum Status {
        ACTIVE,
        CANCELLED,
        COMPLETED
    }

    @PrePersist
    private void ensureId() {
        if (this.eventId == null || this.eventId.isEmpty()) {
            this.eventId = UUID.randomUUID().toString().replace("-", "");
        }
    }

    // Convenience methods
    public boolean isMultiDay() {
        return endDate != null && !endDate.equals(startDate);
    }

    public boolean isTimeSpecific() {
        return startTime != null && endTime != null;
    }

    public boolean isRecurring() {
        return recurrencePattern != null && !recurrencePattern.isEmpty();
    }

    public boolean isClassSpecific() {
        return AudienceType.CLASS_SPECIFIC.equals(this.audienceType) && targetClassId != null;
    }

    public boolean isTeacherSpecific() {
        return AudienceType.TEACHER_SPECIFIC.equals(this.audienceType) && targetTeacherId != null;
    }

    public boolean isStudentSpecific() {
        return AudienceType.STUDENT_SPECIFIC.equals(this.audienceType) && targetStudentId != null;
    }
}
