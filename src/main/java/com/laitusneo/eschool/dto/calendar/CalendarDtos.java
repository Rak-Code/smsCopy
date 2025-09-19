package com.laitusneo.eschool.dto.calendar;

import com.laitusneo.eschool.entity.CalendarEvent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class CalendarDtos {

    @Data
    public static class CreateCalendarEventRequest {
        private String schoolId; // Optional - will be extracted from JWT token
        private String sessionId; // Optional - for session-specific events
        
        @NotBlank(message = "Event title is required")
        @Size(max = 255, message = "Event title must not exceed 255 characters")
        private String title;
        
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        private String description;
        
        @NotNull(message = "Event type is required")
        private CalendarEvent.EventType eventType;
        
        @NotNull(message = "Start date is required")
        private LocalDate startDate;
        
        private LocalDate endDate; // Optional - for multi-day events
        
        private LocalTime startTime; // Optional - for specific time events
        private LocalTime endTime; // Optional - for specific time events
        
        private Boolean isAllDay = true;
        
        @NotNull(message = "Audience type is required")
        private CalendarEvent.AudienceType audienceType;
        
        private String targetClassId; // For class-specific events
        private String targetTeacherId; // For teacher-specific events
        private String targetStudentId; // For student-specific events
        
        @Size(max = 255, message = "Location must not exceed 255 characters")
        private String location;
        
        @Size(max = 255, message = "Organizer name must not exceed 255 characters")
        private String organizerName;
        
        @Size(max = 255, message = "Organizer contact must not exceed 255 characters")
        private String organizerContact;
        
        private Integer reminderMinutes; // Reminder in minutes before event
        
        @Size(max = 50, message = "Recurrence pattern must not exceed 50 characters")
        private String recurrencePattern; // e.g., "WEEKLY", "MONTHLY"
        
        private LocalDate recurrenceEndDate; // When recurrence ends
    }

    @Data
    public static class UpdateCalendarEventRequest {
        @NotBlank(message = "Event title is required")
        @Size(max = 255, message = "Event title must not exceed 255 characters")
        private String title;
        
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        private String description;
        
        @NotNull(message = "Event type is required")
        private CalendarEvent.EventType eventType;
        
        @NotNull(message = "Start date is required")
        private LocalDate startDate;
        
        private LocalDate endDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private Boolean isAllDay;
        
        @NotNull(message = "Audience type is required")
        private CalendarEvent.AudienceType audienceType;
        
        private String targetClassId;
        private String targetTeacherId;
        private String targetStudentId;
        
        @Size(max = 255, message = "Location must not exceed 255 characters")
        private String location;
        
        @Size(max = 255, message = "Organizer name must not exceed 255 characters")
        private String organizerName;
        
        @Size(max = 255, message = "Organizer contact must not exceed 255 characters")
        private String organizerContact;
        
        private Integer reminderMinutes;
        
        @Size(max = 50, message = "Recurrence pattern must not exceed 50 characters")
        private String recurrencePattern;
        
        private LocalDate recurrenceEndDate;
        
        @NotNull(message = "Status is required")
        private CalendarEvent.Status status;
    }

    @Data
    public static class CalendarEventResponse {
        private String eventId;
        private String schoolId;
        private String sessionId;
        private String title;
        private String description;
        private CalendarEvent.EventType eventType;
        private LocalDate startDate;
        private LocalDate endDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private Boolean isAllDay;
        private CalendarEvent.AudienceType audienceType;
        private String targetClassId;
        private String targetTeacherId;
        private String targetStudentId;
        private String location;
        private String organizerName;
        private String organizerContact;
        private Integer reminderMinutes;
        private String recurrencePattern;
        private LocalDate recurrenceEndDate;
        private CalendarEvent.Status status;
        private String createdBy;
        private String createdAt;
        private String updatedAt;
        
        // Additional computed fields
        private Boolean isMultiDay;
        private Boolean isTimeSpecific;
        private Boolean isRecurring;
    }

    @Data
    public static class CalendarEventFilter {
        private String schoolId; // Will be extracted from JWT token
        private String sessionId;
        private CalendarEvent.EventType eventType;
        private CalendarEvent.AudienceType audienceType;
        private String targetClassId;
        private String targetTeacherId;
        private String targetStudentId;
        private LocalDate startDateFrom;
        private LocalDate startDateTo;
        private LocalDate endDateFrom;
        private LocalDate endDateTo;
        private CalendarEvent.Status status;
        private String searchTerm; // Search in title and description
        private Integer page = 0;
        private Integer size = 20;
        private String sortBy = "startDate";
        private String sortDirection = "ASC";
        private Boolean includeDetails = true;
        
        // Quick filter options for common use cases
        private String quickFilter; // UPCOMING, OVERDUE, TODAY, THIS_WEEK, THIS_MONTH, CURRENT_SESSION, RECURRING
        private Integer upcomingDays; // For upcoming events (default 7 days)
        private LocalDate specificDate; // For events on a specific date
        private String createdBy; // Filter by creator
        private Boolean isRecurring; // Filter recurring events
        private Boolean isMultiDay; // Filter multi-day events
        private Boolean isAllDay; // Filter all-day events
        private String location; // Filter by location
        
        // Helper method to apply quick filters
        public void applyQuickFilter() {
            LocalDate today = LocalDate.now();
            
            if (quickFilter != null) {
                switch (quickFilter.toUpperCase()) {
                    case "UPCOMING":
                        this.startDateFrom = today;
                        this.startDateTo = today.plusDays(upcomingDays != null ? upcomingDays : 7);
                        this.status = CalendarEvent.Status.ACTIVE;
                        break;
                    case "OVERDUE":
                        this.endDateTo = today.minusDays(1);
                        this.status = CalendarEvent.Status.ACTIVE;
                        break;
                    case "TODAY":
                        this.startDateFrom = today;
                        this.startDateTo = today;
                        break;
                    case "THIS_WEEK":
                        this.startDateFrom = today.minusDays(today.getDayOfWeek().getValue() - 1);
                        this.startDateTo = this.startDateFrom.plusDays(6);
                        break;
                    case "THIS_MONTH":
                        this.startDateFrom = today.withDayOfMonth(1);
                        this.startDateTo = today.withDayOfMonth(today.lengthOfMonth());
                        break;
                    case "RECURRING":
                        this.isRecurring = true;
                        break;
                }
            }
            
            if (specificDate != null) {
                this.startDateFrom = specificDate;
                this.startDateTo = specificDate;
            }
        }
    }

    @Data
    public static class CalendarEventListResponse {
        private List<CalendarEventResponse> events;
        private Long totalElements;
        private Integer totalPages;
        private Integer currentPage;
        private Integer pageSize;
        private Boolean hasNext;
        private Boolean hasPrevious;

        public CalendarEventListResponse() {}

        public CalendarEventListResponse(List<CalendarEventResponse> events, Long totalElements, 
                                       Integer totalPages, Integer currentPage, Integer pageSize, 
                                       Boolean hasNext, Boolean hasPrevious) {
            this.events = events;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
            this.currentPage = currentPage;
            this.pageSize = pageSize;
            this.hasNext = hasNext;
            this.hasPrevious = hasPrevious;
        }
    }

    @Data
    public static class CalendarReportRequest {
        private String schoolId; // Will be extracted from JWT token
        private String sessionId;
        private CalendarEvent.EventType eventType;
        private CalendarEvent.AudienceType audienceType;
        private String targetClassId;
        private String targetTeacherId;
        private String targetStudentId;
        private LocalDate reportStartDate;
        private LocalDate reportEndDate;
        private String reportFormat = "JSON"; // JSON, EXCEL, PDF
        private Boolean includeDetails = true;
    }

    @Data
    public static class CalendarReportResponse {
        private String reportId;
        private String reportType;
        private String reportFormat;
        private LocalDate generatedDate;
        private String generatedBy;
        private String schoolId;
        private String sessionId;
        private LocalDate reportStartDate;
        private LocalDate reportEndDate;
        private Long totalEvents;
        private Long totalHolidays;
        private Long totalEventsCount;
        private Long totalMeetings;
        private String downloadUrl; // For file-based reports
        private Object reportData; // For JSON reports
    }

    @Data
    public static class CalendarStatsResponse {
        private String schoolId;
        private String sessionId;
        private LocalDate statsDate;
        private Long totalEvents;
        private Long activeEvents;
        private Long cancelledEvents;
        private Long completedEvents;
        private Long totalHolidays;
        private Long totalEventsCount;
        private Long totalMeetings;
        private Long upcomingEvents; // Events in next 7 days
        private Long overdueEvents; // Past events that are not completed
        private List<EventTypeStats> eventTypeStats;
        private List<AudienceTypeStats> audienceTypeStats;

        public CalendarStatsResponse() {}

        public CalendarStatsResponse(String schoolId, String sessionId, LocalDate statsDate, 
                                   Long totalEvents, Long activeEvents, Long cancelledEvents, 
                                   Long completedEvents, Long totalHolidays, Long totalEventsCount, 
                                   Long totalMeetings, Long upcomingEvents, Long overdueEvents, 
                                   List<EventTypeStats> eventTypeStats, List<AudienceTypeStats> audienceTypeStats) {
            this.schoolId = schoolId;
            this.sessionId = sessionId;
            this.statsDate = statsDate;
            this.totalEvents = totalEvents;
            this.activeEvents = activeEvents;
            this.cancelledEvents = cancelledEvents;
            this.completedEvents = completedEvents;
            this.totalHolidays = totalHolidays;
            this.totalEventsCount = totalEventsCount;
            this.totalMeetings = totalMeetings;
            this.upcomingEvents = upcomingEvents;
            this.overdueEvents = overdueEvents;
            this.eventTypeStats = eventTypeStats;
            this.audienceTypeStats = audienceTypeStats;
        }
    }

    @Data
    public static class EventTypeStats {
        private CalendarEvent.EventType eventType;
        private Long count;
        private Long activeCount;
        private Long cancelledCount;
        private Long completedCount;

        public EventTypeStats() {}

        public EventTypeStats(CalendarEvent.EventType eventType, Long count, Long activeCount, 
                            Long cancelledCount, Long completedCount) {
            this.eventType = eventType;
            this.count = count;
            this.activeCount = activeCount;
            this.cancelledCount = cancelledCount;
            this.completedCount = completedCount;
        }
    }

    @Data
    public static class AudienceTypeStats {
        private CalendarEvent.AudienceType audienceType;
        private Long count;
        private Long activeCount;
        private Long cancelledCount;
        private Long completedCount;

        public AudienceTypeStats() {}

        public AudienceTypeStats(CalendarEvent.AudienceType audienceType, Long count, Long activeCount, 
                               Long cancelledCount, Long completedCount) {
            this.audienceType = audienceType;
            this.count = count;
            this.activeCount = activeCount;
            this.cancelledCount = cancelledCount;
            this.completedCount = completedCount;
        }
    }

    @Data
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private String timestamp;

        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
            this.timestamp = java.time.LocalDateTime.now().toString();
        }
    }
}
