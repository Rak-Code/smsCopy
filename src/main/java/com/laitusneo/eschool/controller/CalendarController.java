package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.dto.calendar.CalendarDtos.*;
import com.laitusneo.eschool.service.CalendarService;
import com.laitusneo.eschool.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/calendar")
@CrossOrigin(origins = "*")
@Tag(name = "Calendar Management", description = "APIs for managing calendar events, holidays, and meetings")
public class CalendarController {

    @Autowired
    private CalendarService calendarService;

    @Autowired
    private JwtUtil jwtUtil;

    // Extract school ID and user info from JWT token
    private String extractSchoolIdFromToken(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return jwtUtil.extractClaim(token, claims -> claims.get("schoolId", String.class));
    }

    private String extractUserIdFromToken(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return jwtUtil.extractClaim(token, claims -> claims.get("userId", String.class));
    }

    private String extractUserRoleFromToken(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return jwtUtil.extractClaim(token, claims -> claims.get("role", String.class));
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        throw new IllegalArgumentException("Invalid or missing JWT token");
    }

    // ========== SCHOOL ADMIN ONLY ENDPOINTS ==========

    @PostMapping("/events")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Create a new calendar event", description = "School admins can create holidays, events, or meetings")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Event created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden - School admin access required")
    })
    public ResponseEntity<ApiResponse<CalendarEventResponse>> createCalendarEvent(
            @Valid @RequestBody CreateCalendarEventRequest request,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);
            String userId = extractUserIdFromToken(httpRequest);

            CalendarEventResponse response = calendarService.createCalendarEvent(request, schoolId, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(true, "Calendar event created successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to create calendar event: " + e.getMessage(), null));
        }
    }

    @PutMapping("/events/{eventId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Update a calendar event", description = "School admins can update existing events")
    public ResponseEntity<ApiResponse<CalendarEventResponse>> updateCalendarEvent(
            @PathVariable String eventId,
            @Valid @RequestBody UpdateCalendarEventRequest request,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);

            CalendarEventResponse response = calendarService.updateCalendarEvent(eventId, request, schoolId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar event updated successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to update calendar event: " + e.getMessage(), null));
        }
    }

    @DeleteMapping("/events/{eventId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Delete a calendar event", description = "School admins can delete events")
    public ResponseEntity<ApiResponse<Void>> deleteCalendarEvent(
            @PathVariable String eventId,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);

            calendarService.deleteCalendarEvent(eventId, schoolId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar event deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to delete calendar event: " + e.getMessage(), null));
        }
    }

    @PatchMapping("/events/{eventId}/cancel")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Cancel a calendar event", description = "School admins can cancel events")
    public ResponseEntity<ApiResponse<CalendarEventResponse>> cancelEvent(
            @PathVariable String eventId,
            @RequestParam(required = false) String reason,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);

            CalendarEventResponse response = calendarService.cancelEvent(eventId, schoolId, reason);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar event cancelled successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to cancel calendar event: " + e.getMessage(), null));
        }
    }

    @PatchMapping("/events/{eventId}/complete")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Mark a calendar event as completed", description = "School admins can mark events as completed")
    public ResponseEntity<ApiResponse<CalendarEventResponse>> completeEvent(
            @PathVariable String eventId,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);

            CalendarEventResponse response = calendarService.completeEvent(eventId, schoolId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar event marked as completed", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to complete calendar event: " + e.getMessage(), null));
        }
    }

    @PostMapping("/reports/generate")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Generate calendar report", description = "School admins can generate reports of calendar events")
    public ResponseEntity<ApiResponse<CalendarReportResponse>> generateCalendarReport(
            @Valid @RequestBody CalendarReportRequest request,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);
            String userId = extractUserIdFromToken(httpRequest);

            CalendarReportResponse response = calendarService.generateCalendarReport(request, schoolId, userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar report generated successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to generate calendar report: " + e.getMessage(), null));
        }
    }

    // ========== CONSOLIDATED READ-ONLY ENDPOINTS (ALL AUTHENTICATED USERS) ==========

    @GetMapping("/events")
    @Operation(summary = "Get calendar events with comprehensive filtering", 
               description = "Get calendar events with extensive filtering options including quick filters for common use cases. Supports all previous endpoints through filtering parameters.")
    public ResponseEntity<ApiResponse<CalendarEventListResponse>> getAllCalendarEvents(
            // Basic filters
            @RequestParam(required = false) String sessionId,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String audienceType,
            @RequestParam(required = false) String targetClassId,
            @RequestParam(required = false) String targetTeacherId,
            @RequestParam(required = false) String targetStudentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDateTo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String searchTerm,
            
            // Quick filters for common use cases
            @RequestParam(required = false) String quickFilter, // UPCOMING, OVERDUE, TODAY, THIS_WEEK, THIS_MONTH, CURRENT_SESSION, RECURRING
            @RequestParam(required = false) Integer upcomingDays, // For upcoming events (default 7 days)
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate specificDate, // For events on a specific date
            @RequestParam(required = false) String createdBy, // Filter by creator
            @RequestParam(required = false) Boolean isRecurring, // Filter recurring events
            @RequestParam(required = false) Boolean isMultiDay, // Filter multi-day events
            @RequestParam(required = false) Boolean isAllDay, // Filter all-day events
            @RequestParam(required = false) String location, // Filter by location
            
            // Pagination and sorting
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);
            String userId = extractUserIdFromToken(httpRequest);
            String userRole = extractUserRoleFromToken(httpRequest);

            // Create comprehensive filter object
            CalendarEventFilter filter = new CalendarEventFilter();
            filter.setSchoolId(schoolId);
            filter.setSessionId(sessionId);
            if (eventType != null) {
                filter.setEventType(com.laitusneo.eschool.entity.CalendarEvent.EventType.valueOf(eventType.toUpperCase()));
            }
            if (audienceType != null) {
                filter.setAudienceType(com.laitusneo.eschool.entity.CalendarEvent.AudienceType.valueOf(audienceType.toUpperCase()));
            }
            filter.setTargetClassId(targetClassId);
            filter.setTargetTeacherId(targetTeacherId);
            filter.setTargetStudentId(targetStudentId);
            filter.setStartDateFrom(startDateFrom);
            filter.setStartDateTo(startDateTo);
            filter.setEndDateFrom(endDateFrom);
            filter.setEndDateTo(endDateTo);
            if (status != null) {
                filter.setStatus(com.laitusneo.eschool.entity.CalendarEvent.Status.valueOf(status.toUpperCase()));
            }
            filter.setSearchTerm(searchTerm);
            
            // Set quick filter options
            filter.setQuickFilter(quickFilter);
            filter.setUpcomingDays(upcomingDays);
            filter.setSpecificDate(specificDate);
            filter.setCreatedBy(createdBy);
            filter.setIsRecurring(isRecurring);
            filter.setIsMultiDay(isMultiDay);
            filter.setIsAllDay(isAllDay);
            filter.setLocation(location);
            
            // Set pagination
            filter.setPage(page);
            filter.setSize(size);
            filter.setSortBy(sortBy);
            filter.setSortDirection(sortDirection);

            CalendarEventListResponse response = calendarService.getAllCalendarEvents(filter, schoolId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar events retrieved successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to retrieve calendar events: " + e.getMessage(), null));
        }
    }

    @GetMapping("/events/{eventId}")
    @Operation(summary = "Get calendar event by ID", description = "Get a specific calendar event by its ID")
    public ResponseEntity<ApiResponse<CalendarEventResponse>> getCalendarEventById(
            @PathVariable String eventId,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);
            String userId = extractUserIdFromToken(httpRequest);
            String userRole = extractUserRoleFromToken(httpRequest);

            // Check if user can view this event
            if (!calendarService.canUserViewEvent(eventId, schoolId, userId, userRole)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse<>(false, "Access denied to this calendar event", null));
            }

            CalendarEventResponse response = calendarService.getCalendarEventById(eventId, schoolId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar event retrieved successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to retrieve calendar event: " + e.getMessage(), null));
        }
    }

    @GetMapping("/stats")
    @Operation(summary = "Get calendar statistics", description = "Get calendar statistics and summary")
    public ResponseEntity<ApiResponse<CalendarStatsResponse>> getCalendarStats(
            @RequestParam(required = false) String sessionId,
            HttpServletRequest httpRequest) {
        try {
            String schoolId = extractSchoolIdFromToken(httpRequest);

            CalendarStatsResponse response = calendarService.getCalendarStats(schoolId, sessionId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Calendar statistics retrieved successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Failed to retrieve calendar statistics: " + e.getMessage(), null));
        }
    }
}
