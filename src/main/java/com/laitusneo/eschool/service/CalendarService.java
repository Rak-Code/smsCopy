package com.laitusneo.eschool.service;

import com.laitusneo.eschool.dto.calendar.CalendarDtos.*;

import java.time.LocalDate;
import java.util.List;

public interface CalendarService {

    // Create calendar event
    CalendarEventResponse createCalendarEvent(CreateCalendarEventRequest request, String schoolId, String createdBy);

    // Update calendar event
    CalendarEventResponse updateCalendarEvent(String eventId, UpdateCalendarEventRequest request, String schoolId);

    // Delete calendar event
    void deleteCalendarEvent(String eventId, String schoolId);

    // Get calendar event by ID
    CalendarEventResponse getCalendarEventById(String eventId, String schoolId);

    // Get all calendar events with comprehensive filtering and pagination
    CalendarEventListResponse getAllCalendarEvents(CalendarEventFilter filter, String schoolId);

    // Get calendar statistics
    CalendarStatsResponse getCalendarStats(String schoolId, String sessionId);

    // Generate calendar report
    CalendarReportResponse generateCalendarReport(CalendarReportRequest request, String schoolId, String generatedBy);

    // Cancel event
    CalendarEventResponse cancelEvent(String eventId, String schoolId, String reason);

    // Complete event
    CalendarEventResponse completeEvent(String eventId, String schoolId);

    // Validation and utility methods
    void validateEventData(CreateCalendarEventRequest request);
    boolean isDuplicateEvent(String schoolId, String title, LocalDate startDate);
    boolean canUserViewEvent(String eventId, String schoolId, String userId, String userRole);
    boolean canUserModifyEvent(String eventId, String schoolId, String userId, String userRole);
}
