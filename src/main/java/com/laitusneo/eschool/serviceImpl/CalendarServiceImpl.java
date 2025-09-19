package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.dto.calendar.CalendarDtos.*;
import com.laitusneo.eschool.entity.CalendarEvent;
import com.laitusneo.eschool.repository.CalendarEventRepository;
import com.laitusneo.eschool.service.CalendarService;
import com.laitusneo.eschool.user.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CalendarServiceImpl implements CalendarService {

    @Autowired
    private CalendarEventRepository calendarEventRepository;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public CalendarEventResponse createCalendarEvent(CreateCalendarEventRequest request, String schoolId, String createdBy) {
        // Validate event data
        validateEventData(request);

        // Check for duplicate events
        if (isDuplicateEvent(schoolId, request.getTitle(), request.getStartDate())) {
            throw new IllegalArgumentException("An event with the same title and date already exists");
        }

        // Create calendar event entity
        CalendarEvent event = CalendarEvent.builder()
                .schoolId(schoolId)
                .sessionId(request.getSessionId())
                .title(request.getTitle())
                .description(request.getDescription())
                .eventType(request.getEventType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .isAllDay(request.getIsAllDay() != null ? request.getIsAllDay() : true)
                .audienceType(request.getAudienceType())
                .targetClassId(request.getTargetClassId())
                .targetTeacherId(request.getTargetTeacherId())
                .targetStudentId(request.getTargetStudentId())
                .location(request.getLocation())
                .organizerName(request.getOrganizerName())
                .organizerContact(request.getOrganizerContact())
                .reminderMinutes(request.getReminderMinutes())
                .recurrencePattern(request.getRecurrencePattern())
                .recurrenceEndDate(request.getRecurrenceEndDate())
                .status(CalendarEvent.Status.ACTIVE)
                .createdBy(createdBy)
                .build();

        // Save event
        CalendarEvent savedEvent = calendarEventRepository.save(event);

        // Convert to response
        return convertToResponse(savedEvent);
    }

    @Override
    public CalendarEventResponse updateCalendarEvent(String eventId, UpdateCalendarEventRequest request, String schoolId) {
        // Find existing event
        Optional<CalendarEvent> existingEventOpt = calendarEventRepository.findById(eventId);
        if (existingEventOpt.isEmpty()) {
            throw new IllegalArgumentException("Calendar event not found");
        }

        CalendarEvent existingEvent = existingEventOpt.get();

        // Verify school ownership
        if (!schoolId.equals(existingEvent.getSchoolId())) {
            throw new IllegalArgumentException("Event does not belong to this school");
        }

        // Update event fields
        existingEvent.setTitle(request.getTitle());
        existingEvent.setDescription(request.getDescription());
        existingEvent.setEventType(request.getEventType());
        existingEvent.setStartDate(request.getStartDate());
        existingEvent.setEndDate(request.getEndDate());
        existingEvent.setStartTime(request.getStartTime());
        existingEvent.setEndTime(request.getEndTime());
        existingEvent.setIsAllDay(request.getIsAllDay());
        existingEvent.setAudienceType(request.getAudienceType());
        existingEvent.setTargetClassId(request.getTargetClassId());
        existingEvent.setTargetTeacherId(request.getTargetTeacherId());
        existingEvent.setTargetStudentId(request.getTargetStudentId());
        existingEvent.setLocation(request.getLocation());
        existingEvent.setOrganizerName(request.getOrganizerName());
        existingEvent.setOrganizerContact(request.getOrganizerContact());
        existingEvent.setReminderMinutes(request.getReminderMinutes());
        existingEvent.setRecurrencePattern(request.getRecurrencePattern());
        existingEvent.setRecurrenceEndDate(request.getRecurrenceEndDate());
        existingEvent.setStatus(request.getStatus());

        // Save updated event
        CalendarEvent updatedEvent = calendarEventRepository.save(existingEvent);

        // Convert to response
        return convertToResponse(updatedEvent);
    }

    @Override
    public void deleteCalendarEvent(String eventId, String schoolId) {
        // Find existing event
        Optional<CalendarEvent> existingEventOpt = calendarEventRepository.findById(eventId);
        if (existingEventOpt.isEmpty()) {
            throw new IllegalArgumentException("Calendar event not found");
        }

        CalendarEvent existingEvent = existingEventOpt.get();

        // Verify school ownership
        if (!schoolId.equals(existingEvent.getSchoolId())) {
            throw new IllegalArgumentException("Event does not belong to this school");
        }

        // Delete event
        calendarEventRepository.delete(existingEvent);
    }

    @Override
    public CalendarEventResponse getCalendarEventById(String eventId, String schoolId) {
        Optional<CalendarEvent> eventOpt = calendarEventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            throw new IllegalArgumentException("Calendar event not found");
        }

        CalendarEvent event = eventOpt.get();

        // Verify school ownership
        if (!schoolId.equals(event.getSchoolId())) {
            throw new IllegalArgumentException("Event does not belong to this school");
        }

        return convertToResponse(event);
    }

    @Override
    public CalendarEventListResponse getAllCalendarEvents(CalendarEventFilter filter, String schoolId) {
        // Set school ID from filter or parameter
        if (filter.getSchoolId() == null) {
            filter.setSchoolId(schoolId);
        }
        
        // Apply quick filters if specified
        filter.applyQuickFilter();

        // Create pageable object
        Sort sort = Sort.by(
                filter.getSortDirection().equalsIgnoreCase("DESC") ? 
                Sort.Direction.DESC : Sort.Direction.ASC, 
                filter.getSortBy()
        );
        Pageable pageable = PageRequest.of(filter.getPage(), filter.getSize(), sort);

        // Query events with enhanced filters
        Page<CalendarEvent> eventPage = calendarEventRepository.findEventsWithFilters(
                filter.getSchoolId(),
                filter.getSessionId(),
                filter.getEventType(),
                filter.getAudienceType(),
                filter.getTargetClassId(),
                filter.getTargetTeacherId(),
                filter.getTargetStudentId(),
                filter.getStartDateFrom(),
                filter.getStartDateTo(),
                filter.getEndDateFrom(),
                filter.getEndDateTo(),
                filter.getStatus(),
                filter.getSearchTerm(),
                pageable
        );

        // Apply additional filters that may not be supported by repository
        List<CalendarEvent> filteredEvents = eventPage.getContent().stream()
                .filter(event -> {
                    // Filter by creator if specified
                    if (filter.getCreatedBy() != null && !filter.getCreatedBy().equals(event.getCreatedBy())) {
                        return false;
                    }
                    
                    // Filter by recurring status if specified
                    if (filter.getIsRecurring() != null && !filter.getIsRecurring().equals(event.isRecurring())) {
                        return false;
                    }
                    
                    // Filter by multi-day status if specified
                    if (filter.getIsMultiDay() != null && !filter.getIsMultiDay().equals(event.isMultiDay())) {
                        return false;
                    }
                    
                    // Filter by all-day status if specified
                    if (filter.getIsAllDay() != null && !filter.getIsAllDay().equals(event.getIsAllDay())) {
                        return false;
                    }
                    
                    // Filter by location if specified
                    if (filter.getLocation() != null && !filter.getLocation().isEmpty()) {
                        String eventLocation = event.getLocation();
                        if (eventLocation == null || !eventLocation.toLowerCase().contains(filter.getLocation().toLowerCase())) {
                            return false;
                        }
                    }
                    
                    return true;
                })
                .collect(Collectors.toList());

        // Convert to response
        List<CalendarEventResponse> events = filteredEvents
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return new CalendarEventListResponse(
                events,
                eventPage.getTotalElements(),
                eventPage.getTotalPages(),
                eventPage.getNumber(),
                eventPage.getSize(),
                eventPage.hasNext(),
                eventPage.hasPrevious()
        );
    }

    @Override
    public CalendarStatsResponse getCalendarStats(String schoolId, String sessionId) {
        // Get total events count
        long totalEvents = calendarEventRepository.count();

        // Get events by status
        List<Object[]> statusCounts = calendarEventRepository.countEventsByStatus(schoolId);
        long activeEvents = 0, cancelledEvents = 0, completedEvents = 0;
        for (Object[] statusCount : statusCounts) {
            CalendarEvent.Status status = (CalendarEvent.Status) statusCount[0];
            Long count = (Long) statusCount[1];
            switch (status) {
                case ACTIVE -> activeEvents = count;
                case CANCELLED -> cancelledEvents = count;
                case COMPLETED -> completedEvents = count;
            }
        }

        // Get events by type
        List<Object[]> typeCounts = calendarEventRepository.countEventsByType(schoolId, CalendarEvent.Status.ACTIVE);
        long totalHolidays = 0, totalEventsCount = 0, totalMeetings = 0;
        List<EventTypeStats> eventTypeStats = typeCounts.stream().map(typeCount -> {
            CalendarEvent.EventType eventType = (CalendarEvent.EventType) typeCount[0];
            Long count = (Long) typeCount[1];
            return new EventTypeStats(eventType, count, count, 0L, 0L);
        }).collect(Collectors.toList());

        for (Object[] typeCount : typeCounts) {
            CalendarEvent.EventType eventType = (CalendarEvent.EventType) typeCount[0];
            Long count = (Long) typeCount[1];
            switch (eventType) {
                case HOLIDAY -> totalHolidays = count;
                case EVENT -> totalEventsCount = count;
                case MEETING -> totalMeetings = count;
            }
        }

        // Get upcoming events (next 7 days) - using direct query
        LocalDate fromDate = LocalDate.now();
        LocalDate toDate = fromDate.plusDays(7);
        long upcomingEvents = calendarEventRepository.findUpcomingEvents(schoolId, fromDate, toDate, CalendarEvent.Status.ACTIVE).size();

        // Get overdue events - using direct query
        long overdueEvents = calendarEventRepository.findOverdueEvents(schoolId, LocalDate.now(), CalendarEvent.Status.ACTIVE).size();

        // Get audience type stats
        List<Object[]> audienceCounts = calendarEventRepository.countEventsByAudienceType(schoolId, CalendarEvent.Status.ACTIVE);
        List<AudienceTypeStats> audienceTypeStats = audienceCounts.stream().map(audienceCount -> {
            CalendarEvent.AudienceType audienceType = (CalendarEvent.AudienceType) audienceCount[0];
            Long count = (Long) audienceCount[1];
            return new AudienceTypeStats(audienceType, count, count, 0L, 0L);
        }).collect(Collectors.toList());

        return new CalendarStatsResponse(
                schoolId,
                sessionId,
                LocalDate.now(),
                totalEvents,
                activeEvents,
                cancelledEvents,
                completedEvents,
                totalHolidays,
                totalEventsCount,
                totalMeetings,
                upcomingEvents,
                overdueEvents,
                eventTypeStats,
                audienceTypeStats
        );
    }

    @Override
    public CalendarReportResponse generateCalendarReport(CalendarReportRequest request, String schoolId, String generatedBy) {
        // This is a simplified implementation - in a real scenario, you might want to use
        // libraries like Apache POI for Excel or iText for PDF generation
        
        // Get events based on filters
        CalendarEventFilter filter = new CalendarEventFilter();
        filter.setSchoolId(schoolId);
        filter.setSessionId(request.getSessionId());
        filter.setEventType(request.getEventType());
        filter.setAudienceType(request.getAudienceType());
        filter.setTargetClassId(request.getTargetClassId());
        filter.setTargetTeacherId(request.getTargetTeacherId());
        filter.setTargetStudentId(request.getTargetStudentId());
        filter.setStartDateFrom(request.getReportStartDate());
        filter.setEndDateTo(request.getReportEndDate());
        filter.setIncludeDetails(request.getIncludeDetails());

        CalendarEventListResponse events = getAllCalendarEvents(filter, schoolId);

        // Create report response
        CalendarReportResponse report = new CalendarReportResponse();
        report.setReportId(java.util.UUID.randomUUID().toString().replace("-", ""));
        report.setReportType("CALENDAR_EVENTS");
        report.setReportFormat(request.getReportFormat());
        report.setGeneratedDate(LocalDate.now());
        report.setGeneratedBy(generatedBy);
        report.setSchoolId(schoolId);
        report.setSessionId(request.getSessionId());
        report.setReportStartDate(request.getReportStartDate());
        report.setReportEndDate(request.getReportEndDate());
        report.setTotalEvents(events.getTotalElements());
        report.setReportData(events);

        // Calculate type-specific counts
        long totalHolidays = events.getEvents().stream()
                .mapToLong(e -> e.getEventType() == CalendarEvent.EventType.HOLIDAY ? 1 : 0)
                .sum();
        long totalEventsCount = events.getEvents().stream()
                .mapToLong(e -> e.getEventType() == CalendarEvent.EventType.EVENT ? 1 : 0)
                .sum();
        long totalMeetings = events.getEvents().stream()
                .mapToLong(e -> e.getEventType() == CalendarEvent.EventType.MEETING ? 1 : 0)
                .sum();

        report.setTotalHolidays(totalHolidays);
        report.setTotalEventsCount(totalEventsCount);
        report.setTotalMeetings(totalMeetings);

        return report;
    }

    @Override
    public void validateEventData(CreateCalendarEventRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Event title is required");
        }

        if (request.getEventType() == null) {
            throw new IllegalArgumentException("Event type is required");
        }

        if (request.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is required");
        }

        if (request.getAudienceType() == null) {
            throw new IllegalArgumentException("Audience type is required");
        }

        // Validate end date is after start date
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        // Validate time constraints
        if (request.getStartTime() != null && request.getEndTime() != null) {
            if (request.getStartDate().equals(request.getEndDate()) && 
                request.getEndTime().isBefore(request.getStartTime())) {
                throw new IllegalArgumentException("End time must be after start time");
            }
        }

        // Validate audience-specific fields
        switch (request.getAudienceType()) {
            case CLASS_SPECIFIC:
                if (request.getTargetClassId() == null || request.getTargetClassId().trim().isEmpty()) {
                    throw new IllegalArgumentException("Target class ID is required for class-specific events");
                }
                break;
            case TEACHER_SPECIFIC:
                if (request.getTargetTeacherId() == null || request.getTargetTeacherId().trim().isEmpty()) {
                    throw new IllegalArgumentException("Target teacher ID is required for teacher-specific events");
                }
                break;
            case STUDENT_SPECIFIC:
                if (request.getTargetStudentId() == null || request.getTargetStudentId().trim().isEmpty()) {
                    throw new IllegalArgumentException("Target student ID is required for student-specific events");
                }
                break;
            case SCHOOL_WIDE:
                // No additional validation needed for school-wide events
                break;
        }
    }

    @Override
    public boolean isDuplicateEvent(String schoolId, String title, LocalDate startDate) {
        Optional<CalendarEvent> existingEvent = calendarEventRepository.findBySchoolIdAndTitleAndStartDateAndStatus(
                schoolId, title, startDate, CalendarEvent.Status.ACTIVE);
        return existingEvent.isPresent();
    }

    @Override
    public CalendarEventResponse cancelEvent(String eventId, String schoolId, String reason) {
        Optional<CalendarEvent> eventOpt = calendarEventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            throw new IllegalArgumentException("Calendar event not found");
        }

        CalendarEvent event = eventOpt.get();
        if (!schoolId.equals(event.getSchoolId())) {
            throw new IllegalArgumentException("Event does not belong to this school");
        }

        event.setStatus(CalendarEvent.Status.CANCELLED);
        CalendarEvent updatedEvent = calendarEventRepository.save(event);

        return convertToResponse(updatedEvent);
    }

    @Override
    public CalendarEventResponse completeEvent(String eventId, String schoolId) {
        Optional<CalendarEvent> eventOpt = calendarEventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            throw new IllegalArgumentException("Calendar event not found");
        }

        CalendarEvent event = eventOpt.get();
        if (!schoolId.equals(event.getSchoolId())) {
            throw new IllegalArgumentException("Event does not belong to this school");
        }

        event.setStatus(CalendarEvent.Status.COMPLETED);
        CalendarEvent updatedEvent = calendarEventRepository.save(event);

        return convertToResponse(updatedEvent);
    }

    @Override
    public boolean canUserViewEvent(String eventId, String schoolId, String userId, String userRole) {
        // School admins can view all events in their school
        if (Role.SCHOOL_ADMIN.toString().equals(userRole)) {
            return true;
        }

        // Get the event
        Optional<CalendarEvent> eventOpt = calendarEventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            return false;
        }

        CalendarEvent event = eventOpt.get();

        // Verify school ownership
        if (!schoolId.equals(event.getSchoolId())) {
            return false;
        }

        // Check audience-specific permissions
        switch (event.getAudienceType()) {
            case SCHOOL_WIDE:
                return true; // All users can view school-wide events
            case CLASS_SPECIFIC:
                // Teachers and students can view class-specific events if they belong to that class
                // This would require additional logic to check class membership
                return true; // Simplified for now
            case TEACHER_SPECIFIC:
                return userId.equals(event.getTargetTeacherId());
            case STUDENT_SPECIFIC:
                return userId.equals(event.getTargetStudentId());
            default:
                return false;
        }
    }

    @Override
    public boolean canUserModifyEvent(String eventId, String schoolId, String userId, String userRole) {
        // Only school admins can modify events
        if (!Role.SCHOOL_ADMIN.toString().equals(userRole)) {
            return false;
        }

        // Get the event
        Optional<CalendarEvent> eventOpt = calendarEventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            return false;
        }

        CalendarEvent event = eventOpt.get();

        // Verify school ownership
        return schoolId.equals(event.getSchoolId());
    }

    // Helper method to convert entity to response
    private CalendarEventResponse convertToResponse(CalendarEvent event) {
        CalendarEventResponse response = new CalendarEventResponse();
        response.setEventId(event.getEventId());
        response.setSchoolId(event.getSchoolId());
        response.setSessionId(event.getSessionId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setEventType(event.getEventType());
        response.setStartDate(event.getStartDate());
        response.setEndDate(event.getEndDate());
        response.setStartTime(event.getStartTime());
        response.setEndTime(event.getEndTime());
        response.setIsAllDay(event.getIsAllDay());
        response.setAudienceType(event.getAudienceType());
        response.setTargetClassId(event.getTargetClassId());
        response.setTargetTeacherId(event.getTargetTeacherId());
        response.setTargetStudentId(event.getTargetStudentId());
        response.setLocation(event.getLocation());
        response.setOrganizerName(event.getOrganizerName());
        response.setOrganizerContact(event.getOrganizerContact());
        response.setReminderMinutes(event.getReminderMinutes());
        response.setRecurrencePattern(event.getRecurrencePattern());
        response.setRecurrenceEndDate(event.getRecurrenceEndDate());
        response.setStatus(event.getStatus());
        response.setCreatedBy(event.getCreatedBy());
        response.setCreatedAt(event.getCreatedAt() != null ? event.getCreatedAt().format(DATE_TIME_FORMATTER) : null);
        response.setUpdatedAt(event.getUpdatedAt() != null ? event.getUpdatedAt().format(DATE_TIME_FORMATTER) : null);
        
        // Set computed fields
        response.setIsMultiDay(event.isMultiDay());
        response.setIsTimeSpecific(event.isTimeSpecific());
        response.setIsRecurring(event.isRecurring());

        return response;
    }
}
