package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.dto.student.IdCardDtos.*;
import com.laitusneo.eschool.entity.Student;
import com.laitusneo.eschool.entity.StudentIdCard;
import com.laitusneo.eschool.repository.StudentIdCardRepository;
import com.laitusneo.eschool.repository.StudentRepository;
import com.laitusneo.eschool.service.StudentIdCardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentIdCardServiceImpl implements StudentIdCardService {

    private final StudentIdCardRepository studentIdCardRepository;
    private final StudentRepository studentRepository;

    // ==================== ID CARD GENERATION ====================

    @Override
    public IdCardResponse generateIdCard(IdCardGenerationRequest request, String generatedBy, String schoolId) {
        log.info("Generating ID card for student: {} in school: {}", request.getStudentId(), schoolId);

        // Validate student exists
        Student student = studentRepository.findByStudentIdAndSchoolId(request.getStudentId(), schoolId)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + request.getStudentId()));

        // Check if student already has an active ID card
        if (studentIdCardRepository.existsByStudentIdAndSchoolIdAndStatus(request.getStudentId(), schoolId, StudentIdCard.Status.ACTIVE)) {
            throw new RuntimeException("Student already has an active ID card");
        }

        // Generate card number
        String cardNumber = generateCardNumber(schoolId);

        // Create ID card entity
        StudentIdCard idCard = StudentIdCard.builder()
                .schoolId(schoolId)
                .studentId(request.getStudentId())
                .cardNumber(cardNumber)
                .issueDate(request.getIssueDate() != null ? request.getIssueDate() : LocalDate.now())
                .expiryDate(request.getExpiryDate())
                .status(StudentIdCard.Status.ACTIVE)
                .qrCode(generateQrCode(request.getStudentId(), schoolId))
                .barcode(generateBarcode(cardNumber))
                .cardTemplateUrl(request.getCardTemplateUrl())
                .generatedBy(generatedBy)
                .notes(request.getNotes())
                .build();

        // Save the ID card
        StudentIdCard savedCard = studentIdCardRepository.save(idCard);
        log.info("ID card generated successfully with ID: {}", savedCard.getCardId());

        return buildIdCardResponse(savedCard, student);
    }

    @Override
    public BulkIdCardGenerationResponse generateBulkIdCards(BulkIdCardGenerationRequest request, String generatedBy, String schoolId) {
        log.info("Generating bulk ID cards for {} students in school: {}", request.getStudentIds().size(), schoolId);

        List<IdCardResponse> generatedCards = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int successfullyGenerated = 0;
        int failed = 0;

        for (String studentId : request.getStudentIds()) {
            try {
                IdCardGenerationRequest singleRequest = IdCardGenerationRequest.builder()
                        .studentId(studentId)
                        .issueDate(request.getIssueDate())
                        .expiryDate(request.getExpiryDate())
                        .cardTemplateUrl(request.getCardTemplateUrl())
                        .notes(request.getNotes())
                        .includeQrCode(request.getIncludeQrCode())
                        .includeBarcode(request.getIncludeBarcode())
                        .includePhoto(request.getIncludePhoto())
                        .cardTheme(request.getCardTheme())
                        .build();

                IdCardResponse response = generateIdCard(singleRequest, generatedBy, schoolId);
                generatedCards.add(response);
                successfullyGenerated++;
            } catch (Exception e) {
                log.error("Failed to generate ID card for student {}: {}", studentId, e.getMessage());
                errors.add("Student " + studentId + ": " + e.getMessage());
                failed++;
            }
        }

        return BulkIdCardGenerationResponse.builder()
                .totalRequested(request.getStudentIds().size())
                .successfullyGenerated(successfullyGenerated)
                .failed(failed)
                .generatedCards(generatedCards)
                .errors(errors)
                .processedAt(LocalDateTime.now())
                .batchId(UUID.randomUUID().toString())
                .build();
    }

    @Override
    public IdCardResponse regenerateIdCard(String studentId, String schoolId, String generatedBy) {
        log.info("Regenerating ID card for student: {} in school: {}", studentId, schoolId);

        // Deactivate existing active card
        Optional<StudentIdCard> existingCard = studentIdCardRepository.findActiveCardByStudentId(studentId, schoolId);
        if (existingCard.isPresent()) {
            StudentIdCard card = existingCard.get();
            card.setStatus(StudentIdCard.Status.INACTIVE);
            studentIdCardRepository.save(card);
        }

        // Generate new card
        IdCardGenerationRequest request = IdCardGenerationRequest.builder()
                .studentId(studentId)
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(1)) // Default 1 year expiry
                .build();

        return generateIdCard(request, generatedBy, schoolId);
    }

    // ==================== ID CARD MANAGEMENT ====================

    @Override
    public IdCardResponse updateIdCard(String cardId, String schoolId, IdCardUpdateRequest request) {
        log.info("Updating ID card: {} in school: {}", cardId, schoolId);

        StudentIdCard idCard = studentIdCardRepository.findByCardIdAndSchoolId(cardId, schoolId)
                .orElseThrow(() -> new RuntimeException("ID card not found with ID: " + cardId));

        // Update fields
        if (request.getStatus() != null) {
            idCard.setStatus(request.getStatus());
        }
        if (request.getExpiryDate() != null) {
            idCard.setExpiryDate(request.getExpiryDate());
        }
        if (request.getNotes() != null) {
            idCard.setNotes(request.getNotes());
        }

        StudentIdCard updatedCard = studentIdCardRepository.save(idCard);
        Student student = studentRepository.findByStudentIdAndSchoolId(updatedCard.getStudentId(), schoolId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return buildIdCardResponse(updatedCard, student);
    }

    @Override
    public IdCardResponse getIdCardById(String cardId, String schoolId) {
        StudentIdCard idCard = studentIdCardRepository.findByCardIdAndSchoolId(cardId, schoolId)
                .orElseThrow(() -> new RuntimeException("ID card not found with ID: " + cardId));

        Student student = studentRepository.findByStudentIdAndSchoolId(idCard.getStudentId(), schoolId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return buildIdCardResponse(idCard, student);
    }

    @Override
    public IdCardResponse getIdCardByNumber(String cardNumber, String schoolId) {
        StudentIdCard idCard = studentIdCardRepository.findByCardNumberAndSchoolId(cardNumber, schoolId)
                .orElseThrow(() -> new RuntimeException("ID card not found with number: " + cardNumber));

        Student student = studentRepository.findByStudentIdAndSchoolId(idCard.getStudentId(), schoolId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return buildIdCardResponse(idCard, student);
    }

    @Override
    public IdCardResponse getActiveIdCardByStudent(String studentId, String schoolId) {
        StudentIdCard idCard = studentIdCardRepository.findActiveCardByStudentId(studentId, schoolId)
                .orElseThrow(() -> new RuntimeException("No active ID card found for student: " + studentId));

        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return buildIdCardResponse(idCard, student);
    }

    @Override
    public List<IdCardResponse> getStudentIdCardHistory(String studentId, String schoolId) {
        List<StudentIdCard> idCards = studentIdCardRepository.findByStudentIdAndSchoolIdOrderByIssueDateDesc(studentId, schoolId);
        Student student = studentRepository.findByStudentIdAndSchoolId(studentId, schoolId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return idCards.stream()
                .map(card -> buildIdCardResponse(card, student))
                .collect(Collectors.toList());
    }

    // ==================== ID CARD LISTING AND SEARCH ====================

    @Override
    public IdCardListResponse getIdCards(String schoolId, IdCardFilterRequest filterRequest) {
        log.info("Getting ID cards for school: {} with filters", schoolId);

        // Create pageable
        Sort sort = Sort.by(Sort.Direction.fromString(filterRequest.getSortDirection()), filterRequest.getSortBy());
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getSize(), sort);

        Page<StudentIdCard> idCardPage;

        if (filterRequest.getSearchTerm() != null && !filterRequest.getSearchTerm().trim().isEmpty()) {
            idCardPage = studentIdCardRepository.searchIdCards(schoolId, filterRequest.getSearchTerm(), pageable);
        } else {
            idCardPage = studentIdCardRepository.findIdCardsWithFilters(
                    schoolId,
                    filterRequest.getStatus(),
                    filterRequest.getIssueDateFrom(),
                    filterRequest.getIssueDateTo(),
                    filterRequest.getExpiryDateFrom(),
                    filterRequest.getExpiryDateTo(),
                    filterRequest.getGeneratedBy(),
                    pageable
            );
        }

        List<IdCardSummaryResponse> summaryResponses = idCardPage.getContent().stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());

        return IdCardListResponse.builder()
                .idCards(summaryResponses)
                .totalElements((int) idCardPage.getTotalElements())
                .totalPages(idCardPage.getTotalPages())
                .currentPage(idCardPage.getNumber())
                .pageSize(idCardPage.getSize())
                .hasNext(idCardPage.hasNext())
                .hasPrevious(idCardPage.hasPrevious())
                .build();
    }

    @Override
    public List<IdCardSummaryResponse> getIdCardsByClass(String classId, String schoolId) {
        List<StudentIdCard> idCards = studentIdCardRepository.findActiveIdCardsByClass(schoolId, classId);
        return idCards.stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IdCardSummaryResponse> getActiveIdCards(String schoolId) {
        List<StudentIdCard> idCards = studentIdCardRepository.findBySchoolIdAndStatus(schoolId, StudentIdCard.Status.ACTIVE);
        return idCards.stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IdCardSummaryResponse> getExpiredIdCards(String schoolId) {
        List<StudentIdCard> idCards = studentIdCardRepository.findExpiredCards(schoolId, LocalDate.now());
        return idCards.stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IdCardSummaryResponse> getCardsExpiringSoon(String schoolId, int days) {
        LocalDate currentDate = LocalDate.now();
        LocalDate futureDate = currentDate.plusDays(days);
        List<StudentIdCard> idCards = studentIdCardRepository.findCardsExpiringSoon(schoolId, currentDate, futureDate);
        return idCards.stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    // ==================== ID CARD STATUS MANAGEMENT ====================

    @Override
    public IdCardResponse activateIdCard(String cardId, String schoolId) {
        return updateCardStatus(cardId, schoolId, StudentIdCard.Status.ACTIVE);
    }

    @Override
    public IdCardResponse deactivateIdCard(String cardId, String schoolId) {
        return updateCardStatus(cardId, schoolId, StudentIdCard.Status.INACTIVE);
    }

    @Override
    public IdCardResponse markCardAsLost(String cardId, String schoolId) {
        return updateCardStatus(cardId, schoolId, StudentIdCard.Status.LOST);
    }

    @Override
    public IdCardResponse markCardAsDamaged(String cardId, String schoolId) {
        return updateCardStatus(cardId, schoolId, StudentIdCard.Status.DAMAGED);
    }

    @Override
    public IdCardResponse markCardAsExpired(String cardId, String schoolId) {
        return updateCardStatus(cardId, schoolId, StudentIdCard.Status.EXPIRED);
    }

    private IdCardResponse updateCardStatus(String cardId, String schoolId, StudentIdCard.Status status) {
        StudentIdCard idCard = studentIdCardRepository.findByCardIdAndSchoolId(cardId, schoolId)
                .orElseThrow(() -> new RuntimeException("ID card not found with ID: " + cardId));

        idCard.setStatus(status);
        StudentIdCard updatedCard = studentIdCardRepository.save(idCard);

        Student student = studentRepository.findByStudentIdAndSchoolId(updatedCard.getStudentId(), schoolId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return buildIdCardResponse(updatedCard, student);
    }

    // ==================== ID CARD TEMPLATES ====================

    @Override
    public List<IdCardTemplateResponse> getAvailableTemplates() {
        // Return default templates - in a real implementation, these would come from a database
        return Arrays.asList(
                IdCardTemplateResponse.builder()
                        .templateId("DEFAULT")
                        .templateName("Default Template")
                        .templateUrl("/templates/id-cards/default")
                        .previewUrl("/templates/id-cards/default/preview")
                        .description("Standard ID card template")
                        .isDefault(true)
                        .supportedFormats(Arrays.asList("PDF", "PNG", "JPEG"))
                        .dimensions(IdCardTemplateResponse.IdCardDimensions.builder()
                                .width(85.6)
                                .height(54.0)
                                .orientation("LANDSCAPE")
                                .build())
                        .build(),
                IdCardTemplateResponse.builder()
                        .templateId("MODERN")
                        .templateName("Modern Template")
                        .templateUrl("/templates/id-cards/modern")
                        .previewUrl("/templates/id-cards/modern/preview")
                        .description("Modern design ID card template")
                        .isDefault(false)
                        .supportedFormats(Arrays.asList("PDF", "PNG", "JPEG"))
                        .dimensions(IdCardTemplateResponse.IdCardDimensions.builder()
                                .width(85.6)
                                .height(54.0)
                                .orientation("LANDSCAPE")
                                .build())
                        .build()
        );
    }

    @Override
    public IdCardTemplateResponse getDefaultTemplate() {
        return getAvailableTemplates().stream()
                .filter(IdCardTemplateResponse::getIsDefault)
                .findFirst()
                .orElse(getAvailableTemplates().get(0));
    }

    @Override
    public IdCardTemplateResponse getTemplateById(String templateId) {
        return getAvailableTemplates().stream()
                .filter(template -> template.getTemplateId().equals(templateId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + templateId));
    }

    // ==================== ID CARD PRINTING ====================

    @Override
    public IdCardPrintResponse generatePrintFile(IdCardPrintRequest request, String schoolId) {
        log.info("Generating print file for {} ID cards", request.getCardIds().size());

        // In a real implementation, this would generate actual print files
        String printJobId = UUID.randomUUID().toString();
        String printFileUrl = "/print-files/" + printJobId + "." + request.getPrintFormat().toLowerCase();

        return IdCardPrintResponse.builder()
                .printJobId(printJobId)
                .printFileUrl(printFileUrl)
                .printFormat(request.getPrintFormat())
                .totalCards(request.getCardIds().size())
                .generatedAt(LocalDateTime.now())
                .fileSizeBytes(1024L * request.getCardIds().size()) // Mock file size
                .downloadExpiresAt(LocalDateTime.now().plusDays(7).toString())
                .cardIds(request.getCardIds())
                .build();
    }

    @Override
    public IdCardPrintResponse printIdCard(String cardId, String schoolId) {
        IdCardPrintRequest request = IdCardPrintRequest.builder()
                .cardIds(Arrays.asList(cardId))
                .build();
        return generatePrintFile(request, schoolId);
    }

    @Override
    public IdCardPrintResponse printMultipleIdCards(List<String> cardIds, String schoolId) {
        IdCardPrintRequest request = IdCardPrintRequest.builder()
                .cardIds(cardIds)
                .build();
        return generatePrintFile(request, schoolId);
    }

    // ==================== STATISTICS AND REPORTS ====================

    @Override
    public IdCardStatisticsResponse getIdCardStatistics(String schoolId) {
        log.info("Getting ID card statistics for school: {}", schoolId);

        // Get basic counts
        Long totalStudents = studentRepository.countBySchoolIdAndStatus(schoolId, Student.Status.ACTIVE);
        Long studentsWithIdCards = studentIdCardRepository.countStudentsWithActiveIdCards(schoolId);
        Long studentsWithoutIdCards = studentIdCardRepository.countStudentsWithoutIdCards(schoolId);

        // Get status breakdown
        List<Object[]> statusStats = studentIdCardRepository.getIdCardStatsByStatus(schoolId);
        IdCardStatisticsResponse.IdCardStatusBreakdown statusBreakdown = new IdCardStatisticsResponse.IdCardStatusBreakdown();
        
        for (Object[] stat : statusStats) {
            StudentIdCard.Status status = (StudentIdCard.Status) stat[0];
            Long count = (Long) stat[1];
            
            switch (status) {
                case ACTIVE:
                    statusBreakdown.setActive(count.intValue());
                    break;
                case INACTIVE:
                    statusBreakdown.setInactive(count.intValue());
                    break;
                case EXPIRED:
                    statusBreakdown.setExpired(count.intValue());
                    break;
                case LOST:
                    statusBreakdown.setLost(count.intValue());
                    break;
                case DAMAGED:
                    statusBreakdown.setDamaged(count.intValue());
                    break;
            }
        }

        // Calculate coverage percentage
        double coverage = totalStudents > 0 ? (studentsWithIdCards.doubleValue() / totalStudents.doubleValue()) * 100 : 0;

        return IdCardStatisticsResponse.builder()
                .schoolId(schoolId)
                .totalStudents(totalStudents.intValue())
                .studentsWithIdCards(studentsWithIdCards.intValue())
                .studentsWithoutIdCards(studentsWithoutIdCards.intValue())
                .activeIdCards(statusBreakdown.getActive() != null ? statusBreakdown.getActive() : 0)
                .expiredIdCards(statusBreakdown.getExpired() != null ? statusBreakdown.getExpired() : 0)
                .inactiveIdCards(statusBreakdown.getInactive() != null ? statusBreakdown.getInactive() : 0)
                .idCardCoverage(coverage)
                .lastGeneratedDate(LocalDate.now()) // This should come from actual data
                .cardsGeneratedThisMonth(0) // This should come from actual data
                .cardsExpiringThisMonth(0) // This should come from actual data
                .statusBreakdown(statusBreakdown)
                .build();
    }

    @Override
    public List<IdCardSummaryResponse> getStudentsWithoutIdCards(String schoolId) {
        // This would require a more complex query to find students without active ID cards
        // For now, return empty list - implement based on actual requirements
        return new ArrayList<>();
    }

    @Override
    public List<IdCardSummaryResponse> getRecentlyGeneratedCards(String schoolId, int days) {
        LocalDate fromDate = LocalDate.now().minusDays(days);
        Pageable pageable = PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "issueDate"));
        List<StudentIdCard> recentCards = studentIdCardRepository.findRecentIdCards(schoolId, pageable);
        
        return recentCards.stream()
                .filter(card -> card.getIssueDate().isAfter(fromDate))
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    // ==================== VALIDATION AND UTILITY ====================

    @Override
    public boolean isCardNumberAvailable(String cardNumber, String schoolId) {
        return !studentIdCardRepository.existsByCardNumberAndSchoolId(cardNumber, schoolId);
    }

    @Override
    public String generateCardNumber(String schoolId) {
        // Generate card number in format: SCH{YYYY}{MM}{DD}{NNNN}
        String prefix = "SCH" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // Find the next sequence number
        Pageable pageable = PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "issueDate", "createdAt"));
        List<String> lastCardNumbers = studentIdCardRepository.findLastCardNumbers(schoolId, pageable);
        
        int nextSequence = 1;
        if (!lastCardNumbers.isEmpty()) {
            String lastCardNumber = lastCardNumbers.get(0);
            if (lastCardNumber.startsWith(prefix)) {
                String sequencePart = lastCardNumber.substring(prefix.length());
                try {
                    nextSequence = Integer.parseInt(sequencePart) + 1;
                } catch (NumberFormatException e) {
                    nextSequence = 1;
                }
            }
        }
        
        return prefix + String.format("%04d", nextSequence);
    }

    @Override
    public String generateQrCode(String studentId, String schoolId) {
        // Generate QR code data - in real implementation, this would create actual QR code
        return "STUDENT:" + studentId + ":SCHOOL:" + schoolId + ":" + System.currentTimeMillis();
    }

    @Override
    public String generateBarcode(String cardNumber) {
        // Generate barcode data - in real implementation, this would create actual barcode
        return "CARD:" + cardNumber + ":" + System.currentTimeMillis();
    }

    // ==================== BULK OPERATIONS ====================

    @Override
    public List<IdCardResponse> bulkUpdateIdCards(String schoolId, List<IdCardUpdateRequest> requests) {
        List<IdCardResponse> responses = new ArrayList<>();
        
        for (IdCardUpdateRequest request : requests) {
            try {
                // This would need cardId in the request - for now, skip
                // IdCardResponse response = updateIdCard(request.getCardId(), schoolId, request);
                // responses.add(response);
                log.debug("Processing bulk update request for school: {} with status: {}", schoolId, request.getStatus());
            } catch (Exception e) {
                log.error("Failed to update ID card: {}", e.getMessage());
            }
        }
        
        return responses;
    }

    @Override
    public BulkIdCardGenerationResponse generateIdCardsForClass(String classId, String schoolId, String generatedBy) {
        // Get all students in the class
        List<StudentIdCard> existingCards = studentIdCardRepository.findActiveIdCardsByClass(schoolId, classId);
        log.debug("Found {} existing cards for class: {}", existingCards.size(), classId);

        // This would require a query to get students by class - for now, return empty response
        BulkIdCardGenerationRequest request = BulkIdCardGenerationRequest.builder()
                .studentIds(new ArrayList<>())
                .build();

        return generateBulkIdCards(request, generatedBy, schoolId);
    }

    @Override
    public void bulkExpireCards(List<String> cardIds, String schoolId) {
        for (String cardId : cardIds) {
            try {
                markCardAsExpired(cardId, schoolId);
            } catch (Exception e) {
                log.error("Failed to expire card {}: {}", cardId, e.getMessage());
            }
        }
    }

    // ==================== CARD RENEWAL ====================

    @Override
    public IdCardResponse renewIdCard(String cardId, String schoolId, LocalDate newExpiryDate) {
        IdCardUpdateRequest request = IdCardUpdateRequest.builder()
                .expiryDate(newExpiryDate)
                .status(StudentIdCard.Status.ACTIVE)
                .build();
        return updateIdCard(cardId, schoolId, request);
    }

    @Override
    public List<IdCardResponse> bulkRenewCards(List<String> cardIds, String schoolId, LocalDate newExpiryDate) {
        List<IdCardResponse> responses = new ArrayList<>();
        
        for (String cardId : cardIds) {
            try {
                IdCardResponse response = renewIdCard(cardId, schoolId, newExpiryDate);
                responses.add(response);
            } catch (Exception e) {
                log.error("Failed to renew card {}: {}", cardId, e.getMessage());
            }
        }
        
        return responses;
    }

    // ==================== SEARCH AND FILTER ====================

    @Override
    public List<IdCardSummaryResponse> searchIdCards(String schoolId, String searchTerm) {
        Pageable pageable = PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "issueDate"));
        Page<StudentIdCard> idCardPage = studentIdCardRepository.searchIdCards(schoolId, searchTerm, pageable);
        
        return idCardPage.getContent().stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IdCardSummaryResponse> getIdCardsByDateRange(String schoolId, LocalDate startDate, LocalDate endDate) {
        List<StudentIdCard> idCards = studentIdCardRepository.findBySchoolIdAndIssueDateBetween(schoolId, startDate, endDate);
        return idCards.stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IdCardSummaryResponse> getIdCardsByStatus(String schoolId, String status) {
        StudentIdCard.Status cardStatus = StudentIdCard.Status.valueOf(status);
        List<StudentIdCard> idCards = studentIdCardRepository.findBySchoolIdAndStatus(schoolId, cardStatus);
        return idCards.stream()
                .map(this::buildIdCardSummaryResponse)
                .collect(Collectors.toList());
    }

    // ==================== INTEGRATION METHODS ====================

    @Override
    public void syncWithAttendanceSystem(String cardId, String schoolId) {
        log.info("Syncing ID card {} with attendance system", cardId);
        // Implementation would sync with attendance system
    }

    @Override
    public void updateStudentPhoto(String studentId, String schoolId, String photoUrl) {
        log.info("Updating student photo for student: {}", studentId);
        // Implementation would update student photo in ID card
    }

    @Override
    public boolean validateCardForAttendance(String cardNumber) {
        Optional<StudentIdCard> idCard = studentIdCardRepository.findByCardNumber(cardNumber);
        return idCard.isPresent() && idCard.get().isValid();
    }

    // ==================== CLEANUP AND MAINTENANCE ====================

    @Override
    public void cleanupExpiredCards(String schoolId) {
        log.info("Cleaning up expired cards for school: {}", schoolId);
        List<StudentIdCard> expiredCards = studentIdCardRepository.findExpiredCards(schoolId, LocalDate.now());
        
        for (StudentIdCard card : expiredCards) {
            card.setStatus(StudentIdCard.Status.EXPIRED);
            studentIdCardRepository.save(card);
        }
        
        log.info("Cleaned up {} expired cards", expiredCards.size());
    }

    @Override
    public void archiveOldCards(String schoolId, LocalDate beforeDate) {
        log.info("Archiving old cards before date: {} for school: {}", beforeDate, schoolId);
        // Implementation would archive old cards
    }

    @Override
    public List<String> findDuplicateCards(String schoolId) {
        log.info("Finding duplicate cards for school: {}", schoolId);
        // Implementation would find duplicate card numbers
        return new ArrayList<>();
    }

    // ==================== HELPER METHODS ====================

    private IdCardResponse buildIdCardResponse(StudentIdCard idCard, Student student) {
        return IdCardResponse.builder()
                .cardId(idCard.getCardId())
                .schoolId(idCard.getSchoolId())
                .studentId(idCard.getStudentId())
                .cardNumber(idCard.getCardNumber())
                .issueDate(idCard.getIssueDate())
                .expiryDate(idCard.getExpiryDate())
                .status(idCard.getStatus())
                .qrCode(idCard.getQrCode())
                .barcode(idCard.getBarcode())
                .cardTemplateUrl(idCard.getCardTemplateUrl())
                .generatedCardUrl(idCard.getGeneratedCardUrl())
                .generatedBy(idCard.getGeneratedBy())
                .generatedAt(idCard.getGeneratedAt())
                .notes(idCard.getNotes())
                .createdAt(idCard.getCreatedAt())
                .updatedAt(idCard.getUpdatedAt())
                .student(IdCardResponse.StudentInfo.builder()
                        .studentId(student.getStudentId())
                        .studentCode(student.getStudentCode())
                        .admissionNumber(student.getAdmissionNumber())
                        .firstName(student.getFirstName())
                        .lastName(student.getLastName())
                        .fullName(student.getFullName())
                        .dateOfBirth(student.getDateOfBirth())
                        .gender(student.getGender().name())
                        .bloodGroup(student.getBloodGroup() != null ? student.getBloodGroup().getDisplayName() : null)
                        .profileImageUrl(student.getProfileImageUrl())
                        .guardianName(student.getGuardianName())
                        .guardianPhone(student.getGuardianPhone())
                        .build())
                .isActive(idCard.isActive())
                .isExpired(idCard.isExpired())
                .isValid(idCard.isValid())
                .daysUntilExpiry(idCard.getExpiryDate() != null ? 
                        (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), idCard.getExpiryDate()) : null)
                .build();
    }

    private IdCardSummaryResponse buildIdCardSummaryResponse(StudentIdCard idCard) {
        return IdCardSummaryResponse.builder()
                .cardId(idCard.getCardId())
                .cardNumber(idCard.getCardNumber())
                .studentName("Student Name") // This would need to be fetched from student
                .studentCode("STU001") // This would need to be fetched from student
                .className("Class Name") // This would need to be fetched from enrollment
                .issueDate(idCard.getIssueDate())
                .expiryDate(idCard.getExpiryDate())
                .status(idCard.getStatus())
                .generatedCardUrl(idCard.getGeneratedCardUrl())
                .isValid(idCard.isValid())
                .daysUntilExpiry(idCard.getExpiryDate() != null ? 
                        (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), idCard.getExpiryDate()) : null)
                .build();
    }
}
