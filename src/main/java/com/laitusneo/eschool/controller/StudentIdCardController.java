package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.dto.student.IdCardDtos.*;
import com.laitusneo.eschool.entity.StudentIdCard;
import com.laitusneo.eschool.service.StudentIdCardService;
import com.laitusneo.eschool.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students/id-cards")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Student ID Card Management", description = "APIs for managing student ID cards")
@SecurityRequirement(name = "bearerAuth")
public class StudentIdCardController {

    private final StudentIdCardService studentIdCardService;

    // ==================== ID CARD GENERATION ====================

    @PostMapping("/generate")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Generate student ID card", description = "Generate ID card for a student. Only SCHOOL_ADMIN can perform this operation.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "ID card generated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied - SCHOOL_ADMIN role required"),
        @ApiResponse(responseCode = "404", description = "Student not found"),
        @ApiResponse(responseCode = "409", description = "Student already has an active ID card")
    })
    public ResponseEntity<IdCardResponse> generateIdCard(
            @Valid @RequestBody IdCardGenerationRequest request) {
        
        log.info("Generating ID card for student: {}", request.getStudentId());
        
        String currentUserId = SecurityUtil.getCurrentUserId();
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        
        IdCardResponse response = studentIdCardService.generateIdCard(request, currentUserId, currentSchoolId);
        
        log.info("ID card generated successfully with ID: {}", response.getCardId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/generate/bulk")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Generate bulk ID cards", description = "Generate ID cards for multiple students.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Bulk ID cards generated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied - SCHOOL_ADMIN role required")
    })
    public ResponseEntity<BulkIdCardGenerationResponse> generateBulkIdCards(
            @Valid @RequestBody BulkIdCardGenerationRequest request) {
        
        log.info("Generating bulk ID cards for {} students", request.getStudentIds().size());
        
        String currentUserId = SecurityUtil.getCurrentUserId();
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        
        BulkIdCardGenerationResponse response = studentIdCardService.generateBulkIdCards(request, currentUserId, currentSchoolId);
        
        log.info("Bulk ID cards generated successfully: {} successful, {} failed", 
                response.getSuccessfullyGenerated(), response.getFailed());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/generate/class/{classId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Generate ID cards for entire class", description = "Generate ID cards for all students in a class.")
    public ResponseEntity<BulkIdCardGenerationResponse> generateIdCardsForClass(
            @Parameter(description = "Class ID") @PathVariable String classId) {
        
        log.info("Generating ID cards for entire class: {}", classId);
        
        String currentUserId = SecurityUtil.getCurrentUserId();
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        
        BulkIdCardGenerationResponse response = studentIdCardService.generateIdCardsForClass(classId, currentSchoolId, currentUserId);
        
        log.info("Class ID cards generated successfully: {} successful, {} failed", 
                response.getSuccessfullyGenerated(), response.getFailed());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/regenerate/{studentId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Regenerate student ID card", description = "Regenerate ID card for a student (replaces existing card).")
    public ResponseEntity<IdCardResponse> regenerateIdCard(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        log.info("Regenerating ID card for student: {}", studentId);
        
        String currentUserId = SecurityUtil.getCurrentUserId();
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        
        IdCardResponse response = studentIdCardService.regenerateIdCard(studentId, currentSchoolId, currentUserId);
        
        log.info("ID card regenerated successfully with ID: {}", response.getCardId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ==================== ID CARD MANAGEMENT ====================

    @PutMapping("/{cardId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Update ID card", description = "Update ID card information.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "ID card updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "403", description = "Access denied - SCHOOL_ADMIN role required"),
        @ApiResponse(responseCode = "404", description = "ID card not found")
    })
    public ResponseEntity<IdCardResponse> updateIdCard(
            @Parameter(description = "Card ID") @PathVariable String cardId,
            @Valid @RequestBody IdCardUpdateRequest request) {
        
        log.info("Updating ID card: {}", cardId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.updateIdCard(cardId, currentSchoolId, request);
        
        log.info("ID card updated successfully: {}", cardId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{cardId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get ID card by ID", description = "Retrieve ID card information by card ID.")
    public ResponseEntity<IdCardResponse> getIdCard(
            @Parameter(description = "Card ID") @PathVariable String cardId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.getIdCardById(cardId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/number/{cardNumber}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get ID card by number", description = "Retrieve ID card information by card number.")
    public ResponseEntity<IdCardResponse> getIdCardByNumber(
            @Parameter(description = "Card Number") @PathVariable String cardNumber) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.getIdCardByNumber(cardNumber, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get active ID card by student", description = "Get active ID card for a student.")
    public ResponseEntity<IdCardResponse> getActiveIdCardByStudent(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.getActiveIdCardByStudent(studentId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}/history")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER') or (hasRole('STUDENT') and @securityUtil.isCurrentUser(#studentId))")
    @Operation(summary = "Get student ID card history", description = "Get complete ID card history for a student.")
    public ResponseEntity<List<IdCardResponse>> getStudentIdCardHistory(
            @Parameter(description = "Student ID") @PathVariable String studentId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardResponse> response = studentIdCardService.getStudentIdCardHistory(studentId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    // ==================== ID CARD LISTING & SEARCH ====================

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get ID cards with filters", description = "Get paginated list of ID cards with various filters.")
    public ResponseEntity<IdCardListResponse> getIdCards(
            @Parameter(description = "School ID") @RequestParam(required = false) String schoolId,
            @Parameter(description = "Student ID") @RequestParam(required = false) String studentId,
            @Parameter(description = "Class ID") @RequestParam(required = false) String classId,
            @Parameter(description = "Section ID") @RequestParam(required = false) String sectionId,
            @Parameter(description = "Status") @RequestParam(required = false) String status,
            @Parameter(description = "Issue Date From (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate issueDateFrom,
            @Parameter(description = "Issue Date To (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate issueDateTo,
            @Parameter(description = "Expiry Date From (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDateFrom,
            @Parameter(description = "Expiry Date To (YYYY-MM-DD)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expiryDateTo,
            @Parameter(description = "Generated By") @RequestParam(required = false) String generatedBy,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "issueDate") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "DESC") String sortDirection,
            @Parameter(description = "Search term") @RequestParam(required = false) String searchTerm) {
        
        String currentSchoolId = schoolId != null ? schoolId : SecurityUtil.getCurrentUserSchoolId();
        
        IdCardFilterRequest filterRequest = IdCardFilterRequest.builder()
                .schoolId(currentSchoolId)
                .studentId(studentId)
                .classId(classId)
                .sectionId(sectionId)
                .status(status != null ? StudentIdCard.Status.valueOf(status) : null)
                .issueDateFrom(issueDateFrom)
                .issueDateTo(issueDateTo)
                .expiryDateFrom(expiryDateFrom)
                .expiryDateTo(expiryDateTo)
                .generatedBy(generatedBy)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .searchTerm(searchTerm)
                .build();
        
        IdCardListResponse response = studentIdCardService.getIdCards(currentSchoolId, filterRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get ID cards by class", description = "Get all ID cards for students in a specific class.")
    public ResponseEntity<List<IdCardSummaryResponse>> getIdCardsByClass(
            @Parameter(description = "Class ID") @PathVariable String classId) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardSummaryResponse> response = studentIdCardService.getIdCardsByClass(classId, currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get active ID cards", description = "Get all active ID cards in the school.")
    public ResponseEntity<List<IdCardSummaryResponse>> getActiveIdCards() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardSummaryResponse> response = studentIdCardService.getActiveIdCards(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get expired ID cards", description = "Get all expired ID cards in the school.")
    public ResponseEntity<List<IdCardSummaryResponse>> getExpiredIdCards() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardSummaryResponse> response = studentIdCardService.getExpiredIdCards(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expiring-soon")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get cards expiring soon", description = "Get ID cards that will expire within specified days.")
    public ResponseEntity<List<IdCardSummaryResponse>> getCardsExpiringSoon(
            @Parameter(description = "Days ahead to check") @RequestParam(defaultValue = "30") int days) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardSummaryResponse> response = studentIdCardService.getCardsExpiringSoon(currentSchoolId, days);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Search ID cards", description = "Search ID cards by card number or student name.")
    public ResponseEntity<List<IdCardSummaryResponse>> searchIdCards(
            @Parameter(description = "Search term") @RequestParam String searchTerm) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardSummaryResponse> response = studentIdCardService.searchIdCards(currentSchoolId, searchTerm);
        
        return ResponseEntity.ok(response);
    }

    // ==================== ID CARD STATUS MANAGEMENT ====================

    @PutMapping("/{cardId}/activate")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Activate ID card", description = "Activate an ID card.")
    public ResponseEntity<IdCardResponse> activateIdCard(
            @Parameter(description = "Card ID") @PathVariable String cardId) {
        
        log.info("Activating ID card: {}", cardId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.activateIdCard(cardId, currentSchoolId);
        
        log.info("ID card activated successfully: {}", cardId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cardId}/deactivate")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Deactivate ID card", description = "Deactivate an ID card.")
    public ResponseEntity<IdCardResponse> deactivateIdCard(
            @Parameter(description = "Card ID") @PathVariable String cardId) {
        
        log.info("Deactivating ID card: {}", cardId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.deactivateIdCard(cardId, currentSchoolId);
        
        log.info("ID card deactivated successfully: {}", cardId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cardId}/mark-lost")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Mark card as lost", description = "Mark an ID card as lost.")
    public ResponseEntity<IdCardResponse> markCardAsLost(
            @Parameter(description = "Card ID") @PathVariable String cardId) {
        
        log.info("Marking ID card as lost: {}", cardId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.markCardAsLost(cardId, currentSchoolId);
        
        log.info("ID card marked as lost successfully: {}", cardId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cardId}/mark-damaged")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Mark card as damaged", description = "Mark an ID card as damaged.")
    public ResponseEntity<IdCardResponse> markCardAsDamaged(
            @Parameter(description = "Card ID") @PathVariable String cardId) {
        
        log.info("Marking ID card as damaged: {}", cardId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.markCardAsDamaged(cardId, currentSchoolId);
        
        log.info("ID card marked as damaged successfully: {}", cardId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{cardId}/renew")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Renew ID card", description = "Renew an ID card with new expiry date.")
    public ResponseEntity<IdCardResponse> renewIdCard(
            @Parameter(description = "Card ID") @PathVariable String cardId,
            @Parameter(description = "New Expiry Date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate newExpiryDate) {
        
        log.info("Renewing ID card: {} with new expiry date: {}", cardId, newExpiryDate);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardResponse response = studentIdCardService.renewIdCard(cardId, currentSchoolId, newExpiryDate);
        
        log.info("ID card renewed successfully: {}", cardId);
        return ResponseEntity.ok(response);
    }

    // ==================== ID CARD TEMPLATES ====================

    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get available templates", description = "Get all available ID card templates.")
    public ResponseEntity<List<IdCardTemplateResponse>> getAvailableTemplates() {
        
        List<IdCardTemplateResponse> response = studentIdCardService.getAvailableTemplates();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/templates/default")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get default template", description = "Get the default ID card template.")
    public ResponseEntity<IdCardTemplateResponse> getDefaultTemplate() {
        
        IdCardTemplateResponse response = studentIdCardService.getDefaultTemplate();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/templates/{templateId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get template by ID", description = "Get ID card template by ID.")
    public ResponseEntity<IdCardTemplateResponse> getTemplateById(
            @Parameter(description = "Template ID") @PathVariable String templateId) {
        
        IdCardTemplateResponse response = studentIdCardService.getTemplateById(templateId);
        return ResponseEntity.ok(response);
    }

    // ==================== ID CARD PRINTING ====================

    @PostMapping("/print")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Generate print file", description = "Generate print file for multiple ID cards.")
    public ResponseEntity<IdCardPrintResponse> generatePrintFile(
            @Valid @RequestBody IdCardPrintRequest request) {
        
        log.info("Generating print file for {} ID cards", request.getCardIds().size());
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardPrintResponse response = studentIdCardService.generatePrintFile(request, currentSchoolId);
        
        log.info("Print file generated successfully: {}", response.getPrintJobId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/print/{cardId}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Print single ID card", description = "Generate print file for a single ID card.")
    public ResponseEntity<IdCardPrintResponse> printIdCard(
            @Parameter(description = "Card ID") @PathVariable String cardId) {
        
        log.info("Printing ID card: {}", cardId);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardPrintResponse response = studentIdCardService.printIdCard(cardId, currentSchoolId);
        
        log.info("ID card print file generated: {}", response.getPrintJobId());
        return ResponseEntity.ok(response);
    }

    // ==================== STATISTICS & REPORTS ====================

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get ID card statistics", description = "Get comprehensive ID card statistics for the school.")
    public ResponseEntity<IdCardStatisticsResponse> getIdCardStatistics() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        IdCardStatisticsResponse response = studentIdCardService.getIdCardStatistics(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/students-without-cards")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get students without ID cards", description = "Get all students who don't have active ID cards.")
    public ResponseEntity<List<IdCardSummaryResponse>> getStudentsWithoutIdCards() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardSummaryResponse> response = studentIdCardService.getStudentsWithoutIdCards(currentSchoolId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recently-generated")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Get recently generated cards", description = "Get ID cards generated within specified days.")
    public ResponseEntity<List<IdCardSummaryResponse>> getRecentlyGeneratedCards(
            @Parameter(description = "Days back to check") @RequestParam(defaultValue = "7") int days) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<IdCardSummaryResponse> response = studentIdCardService.getRecentlyGeneratedCards(currentSchoolId, days);
        
        return ResponseEntity.ok(response);
    }

    // ==================== VALIDATION & UTILITY ====================

    @GetMapping("/validate/card-number/{cardNumber}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Check card number availability", description = "Check if card number is available.")
    public ResponseEntity<Boolean> checkCardNumberAvailability(
            @Parameter(description = "Card Number") @PathVariable String cardNumber) {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        boolean isAvailable = studentIdCardService.isCardNumberAvailable(cardNumber, currentSchoolId);
        
        return ResponseEntity.ok(isAvailable);
    }

    @GetMapping("/generate-card-number")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Generate card number", description = "Generate a new unique card number.")
    public ResponseEntity<String> generateCardNumber() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        String cardNumber = studentIdCardService.generateCardNumber(currentSchoolId);
        
        return ResponseEntity.ok(cardNumber);
    }

    @GetMapping("/validate/attendance/{cardNumber}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'TEACHER')")
    @Operation(summary = "Validate card for attendance", description = "Validate if card can be used for attendance.")
    public ResponseEntity<Boolean> validateCardForAttendance(
            @Parameter(description = "Card Number") @PathVariable String cardNumber) {
        
        boolean isValid = studentIdCardService.validateCardForAttendance(cardNumber);
        return ResponseEntity.ok(isValid);
    }

    // ==================== MAINTENANCE OPERATIONS ====================

    @PostMapping("/cleanup-expired")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Cleanup expired cards", description = "Cleanup and update status of expired cards.")
    public ResponseEntity<Void> cleanupExpiredCards() {
        
        log.info("Cleaning up expired cards");
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        studentIdCardService.cleanupExpiredCards(currentSchoolId);
        
        log.info("Expired cards cleanup completed");
        return ResponseEntity.ok().build();
    }

    @PostMapping("/archive-old")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Archive old cards", description = "Archive old ID cards before a specific date.")
    public ResponseEntity<Void> archiveOldCards(
            @Parameter(description = "Archive cards before this date (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate beforeDate) {
        
        log.info("Archiving old cards before date: {}", beforeDate);
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        studentIdCardService.archiveOldCards(currentSchoolId, beforeDate);
        
        log.info("Old cards archived successfully");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/find-duplicates")
    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @Operation(summary = "Find duplicate cards", description = "Find duplicate card numbers in the system.")
    public ResponseEntity<List<String>> findDuplicateCards() {
        
        String currentSchoolId = SecurityUtil.getCurrentUserSchoolId();
        List<String> duplicates = studentIdCardService.findDuplicateCards(currentSchoolId);
        
        return ResponseEntity.ok(duplicates);
    }
}
