package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.CalendarEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CalendarEventRepository extends JpaRepository<CalendarEvent, String> {

    // Find events by school ID
    List<CalendarEvent> findBySchoolIdAndStatus(String schoolId, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndStatus(String schoolId, CalendarEvent.Status status, Pageable pageable);

    // Find events by school ID and session ID
    List<CalendarEvent> findBySchoolIdAndSessionIdAndStatus(String schoolId, String sessionId, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndSessionIdAndStatus(String schoolId, String sessionId, CalendarEvent.Status status, Pageable pageable);

    // Find events by school ID and event type
    List<CalendarEvent> findBySchoolIdAndEventTypeAndStatus(String schoolId, CalendarEvent.EventType eventType, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndEventTypeAndStatus(String schoolId, CalendarEvent.EventType eventType, CalendarEvent.Status status, Pageable pageable);

    // Find events by school ID and audience type
    List<CalendarEvent> findBySchoolIdAndAudienceTypeAndStatus(String schoolId, CalendarEvent.AudienceType audienceType, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndAudienceTypeAndStatus(String schoolId, CalendarEvent.AudienceType audienceType, CalendarEvent.Status status, Pageable pageable);

    // Find class-specific events
    List<CalendarEvent> findBySchoolIdAndTargetClassIdAndStatus(String schoolId, String targetClassId, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndTargetClassIdAndStatus(String schoolId, String targetClassId, CalendarEvent.Status status, Pageable pageable);

    // Find teacher-specific events
    List<CalendarEvent> findBySchoolIdAndTargetTeacherIdAndStatus(String schoolId, String targetTeacherId, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndTargetTeacherIdAndStatus(String schoolId, String targetTeacherId, CalendarEvent.Status status, Pageable pageable);

    // Find student-specific events
    List<CalendarEvent> findBySchoolIdAndTargetStudentIdAndStatus(String schoolId, String targetStudentId, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndTargetStudentIdAndStatus(String schoolId, String targetStudentId, CalendarEvent.Status status, Pageable pageable);

    // Find events by date range
    List<CalendarEvent> findBySchoolIdAndStartDateBetweenAndStatus(String schoolId, LocalDate startDate, LocalDate endDate, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndStartDateBetweenAndStatus(String schoolId, LocalDate startDate, LocalDate endDate, CalendarEvent.Status status, Pageable pageable);

    // Find events by end date range (for multi-day events)
    List<CalendarEvent> findBySchoolIdAndEndDateBetweenAndStatus(String schoolId, LocalDate startDate, LocalDate endDate, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndEndDateBetweenAndStatus(String schoolId, LocalDate startDate, LocalDate endDate, CalendarEvent.Status status, Pageable pageable);

    // Find events that overlap with a date range
    @Query("SELECT ce FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status " +
           "AND ((ce.startDate <= :endDate AND (ce.endDate IS NULL OR ce.endDate >= :startDate)) " +
           "OR (ce.endDate IS NULL AND ce.startDate >= :startDate AND ce.startDate <= :endDate))")
    List<CalendarEvent> findOverlappingEvents(@Param("schoolId") String schoolId, 
                                            @Param("startDate") LocalDate startDate, 
                                            @Param("endDate") LocalDate endDate, 
                                            @Param("status") CalendarEvent.Status status);

    // Find events by title or description containing search term
    @Query("SELECT ce FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status " +
           "AND (LOWER(ce.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(ce.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<CalendarEvent> findBySchoolIdAndSearchTermAndStatus(@Param("schoolId") String schoolId, 
                                                           @Param("searchTerm") String searchTerm, 
                                                           @Param("status") CalendarEvent.Status status);
    
    @Query("SELECT ce FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status " +
           "AND (LOWER(ce.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(ce.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<CalendarEvent> findBySchoolIdAndSearchTermAndStatus(@Param("schoolId") String schoolId, 
                                                           @Param("searchTerm") String searchTerm, 
                                                           @Param("status") CalendarEvent.Status status, 
                                                           Pageable pageable);

    // Find upcoming events (next N days)
    @Query("SELECT ce FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status " +
           "AND ce.startDate >= :fromDate AND ce.startDate <= :toDate " +
           "ORDER BY ce.startDate ASC, ce.startTime ASC")
    List<CalendarEvent> findUpcomingEvents(@Param("schoolId") String schoolId, 
                                         @Param("fromDate") LocalDate fromDate, 
                                         @Param("toDate") LocalDate toDate, 
                                         @Param("status") CalendarEvent.Status status);

    // Find overdue events (past events that are not completed)
    @Query("SELECT ce FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status " +
           "AND (ce.endDate IS NULL AND ce.startDate < :currentDate) " +
           "OR (ce.endDate IS NOT NULL AND ce.endDate < :currentDate)")
    List<CalendarEvent> findOverdueEvents(@Param("schoolId") String schoolId, 
                                        @Param("currentDate") LocalDate currentDate, 
                                        @Param("status") CalendarEvent.Status status);

    // Count events by type for statistics
    @Query("SELECT ce.eventType, COUNT(ce) FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status GROUP BY ce.eventType")
    List<Object[]> countEventsByType(@Param("schoolId") String schoolId, @Param("status") CalendarEvent.Status status);

    // Count events by audience type for statistics
    @Query("SELECT ce.audienceType, COUNT(ce) FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status GROUP BY ce.audienceType")
    List<Object[]> countEventsByAudienceType(@Param("schoolId") String schoolId, @Param("status") CalendarEvent.Status status);

    // Count events by status for statistics
    @Query("SELECT ce.status, COUNT(ce) FROM CalendarEvent ce WHERE ce.schoolId = :schoolId GROUP BY ce.status")
    List<Object[]> countEventsByStatus(@Param("schoolId") String schoolId);

    // Find events created by a specific user
    List<CalendarEvent> findBySchoolIdAndCreatedByAndStatus(String schoolId, String createdBy, CalendarEvent.Status status);
    
    Page<CalendarEvent> findBySchoolIdAndCreatedByAndStatus(String schoolId, String createdBy, CalendarEvent.Status status, Pageable pageable);

    // Check if event exists by school ID and title and date (for duplicate prevention)
    Optional<CalendarEvent> findBySchoolIdAndTitleAndStartDateAndStatus(String schoolId, String title, LocalDate startDate, CalendarEvent.Status status);

    // Find recurring events
    @Query("SELECT ce FROM CalendarEvent ce WHERE ce.schoolId = :schoolId AND ce.status = :status " +
           "AND ce.recurrencePattern IS NOT NULL AND ce.recurrencePattern != ''")
    List<CalendarEvent> findRecurringEvents(@Param("schoolId") String schoolId, @Param("status") CalendarEvent.Status status);

    // Complex query for filtering with multiple criteria
    @Query("SELECT ce FROM CalendarEvent ce WHERE ce.schoolId = :schoolId " +
           "AND (:sessionId IS NULL OR ce.sessionId = :sessionId) " +
           "AND (:eventType IS NULL OR ce.eventType = :eventType) " +
           "AND (:audienceType IS NULL OR ce.audienceType = :audienceType) " +
           "AND (:targetClassId IS NULL OR ce.targetClassId = :targetClassId) " +
           "AND (:targetTeacherId IS NULL OR ce.targetTeacherId = :targetTeacherId) " +
           "AND (:targetStudentId IS NULL OR ce.targetStudentId = :targetStudentId) " +
           "AND (:startDateFrom IS NULL OR ce.startDate >= :startDateFrom) " +
           "AND (:startDateTo IS NULL OR ce.startDate <= :startDateTo) " +
           "AND (:endDateFrom IS NULL OR ce.endDate >= :endDateFrom OR ce.endDate IS NULL) " +
           "AND (:endDateTo IS NULL OR ce.endDate <= :endDateTo OR ce.endDate IS NULL) " +
           "AND (:status IS NULL OR ce.status = :status) " +
           "AND (:searchTerm IS NULL OR LOWER(ce.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(ce.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<CalendarEvent> findEventsWithFilters(@Param("schoolId") String schoolId,
                                            @Param("sessionId") String sessionId,
                                            @Param("eventType") CalendarEvent.EventType eventType,
                                            @Param("audienceType") CalendarEvent.AudienceType audienceType,
                                            @Param("targetClassId") String targetClassId,
                                            @Param("targetTeacherId") String targetTeacherId,
                                            @Param("targetStudentId") String targetStudentId,
                                            @Param("startDateFrom") LocalDate startDateFrom,
                                            @Param("startDateTo") LocalDate startDateTo,
                                            @Param("endDateFrom") LocalDate endDateFrom,
                                            @Param("endDateTo") LocalDate endDateTo,
                                            @Param("status") CalendarEvent.Status status,
                                            @Param("searchTerm") String searchTerm,
                                            Pageable pageable);
}
