package com.laitusneo.eschool.service;

import com.laitusneo.eschool.dto.student.IdCardDtos.*;

import java.time.LocalDate;
import java.util.List;

public interface StudentIdCardService {

    // ID Card Generation
    IdCardResponse generateIdCard(IdCardGenerationRequest request, String generatedBy, String schoolId);
    
    BulkIdCardGenerationResponse generateBulkIdCards(BulkIdCardGenerationRequest request, String generatedBy, String schoolId);
    
    IdCardResponse regenerateIdCard(String studentId, String schoolId, String generatedBy);

    // ID Card Management
    IdCardResponse updateIdCard(String cardId, String schoolId, IdCardUpdateRequest request);
    
    IdCardResponse getIdCardById(String cardId, String schoolId);
    
    IdCardResponse getIdCardByNumber(String cardNumber, String schoolId);
    
    IdCardResponse getActiveIdCardByStudent(String studentId, String schoolId);
    
    List<IdCardResponse> getStudentIdCardHistory(String studentId, String schoolId);

    // ID Card Listing and Search
    IdCardListResponse getIdCards(String schoolId, IdCardFilterRequest filterRequest);
    
    List<IdCardSummaryResponse> getIdCardsByClass(String classId, String schoolId);
    
    List<IdCardSummaryResponse> getActiveIdCards(String schoolId);
    
    List<IdCardSummaryResponse> getExpiredIdCards(String schoolId);
    
    List<IdCardSummaryResponse> getCardsExpiringSoon(String schoolId, int days);

    // ID Card Status Management
    IdCardResponse activateIdCard(String cardId, String schoolId);
    
    IdCardResponse deactivateIdCard(String cardId, String schoolId);
    
    IdCardResponse markCardAsLost(String cardId, String schoolId);
    
    IdCardResponse markCardAsDamaged(String cardId, String schoolId);
    
    IdCardResponse markCardAsExpired(String cardId, String schoolId);

    // ID Card Templates
    List<IdCardTemplateResponse> getAvailableTemplates();
    
    IdCardTemplateResponse getDefaultTemplate();
    
    IdCardTemplateResponse getTemplateById(String templateId);

    // ID Card Printing
    IdCardPrintResponse generatePrintFile(IdCardPrintRequest request, String schoolId);
    
    IdCardPrintResponse printIdCard(String cardId, String schoolId);
    
    IdCardPrintResponse printMultipleIdCards(List<String> cardIds, String schoolId);

    // Statistics and Reports
    IdCardStatisticsResponse getIdCardStatistics(String schoolId);
    
    List<IdCardSummaryResponse> getStudentsWithoutIdCards(String schoolId);
    
    List<IdCardSummaryResponse> getRecentlyGeneratedCards(String schoolId, int days);

    // Validation and Utility
    boolean isCardNumberAvailable(String cardNumber, String schoolId);
    
    String generateCardNumber(String schoolId);
    
    String generateQrCode(String studentId, String schoolId);
    
    String generateBarcode(String cardNumber);

    // Bulk Operations
    List<IdCardResponse> bulkUpdateIdCards(String schoolId, List<IdCardUpdateRequest> requests);
    
    BulkIdCardGenerationResponse generateIdCardsForClass(String classId, String schoolId, String generatedBy);
    
    void bulkExpireCards(List<String> cardIds, String schoolId);

    // Card Renewal
    IdCardResponse renewIdCard(String cardId, String schoolId, LocalDate newExpiryDate);
    
    List<IdCardResponse> bulkRenewCards(List<String> cardIds, String schoolId, LocalDate newExpiryDate);

    // Search and Filter
    List<IdCardSummaryResponse> searchIdCards(String schoolId, String searchTerm);
    
    List<IdCardSummaryResponse> getIdCardsByDateRange(String schoolId, LocalDate startDate, LocalDate endDate);
    
    List<IdCardSummaryResponse> getIdCardsByStatus(String schoolId, String status);

    // Integration Methods
    void syncWithAttendanceSystem(String cardId, String schoolId);
    
    void updateStudentPhoto(String studentId, String schoolId, String photoUrl);
    
    boolean validateCardForAttendance(String cardNumber);

    // Cleanup and Maintenance
    void cleanupExpiredCards(String schoolId);
    
    void archiveOldCards(String schoolId, LocalDate beforeDate);
    
    List<String> findDuplicateCards(String schoolId);
}
