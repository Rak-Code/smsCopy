package com.laitusneo.eschool.dto.student;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.laitusneo.eschool.entity.StudentIdCard;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class IdCardDtos {

    // ==================== REQUEST DTOs ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardGenerationRequest {

        @NotBlank(message = "Student ID is required")
        private String studentId;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate issueDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate expiryDate;

        private String cardTemplateUrl;
        private String notes;

        // Card customization options
        @Builder.Default
        private Boolean includeQrCode = true;
        @Builder.Default
        private Boolean includeBarcode = true;
        @Builder.Default
        private Boolean includePhoto = true;
        @Builder.Default
        private String cardTheme = "DEFAULT"; // DEFAULT, BLUE, GREEN, etc.
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkIdCardGenerationRequest {

        @NotEmpty(message = "Student IDs list cannot be empty")
        private List<String> studentIds;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate issueDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate expiryDate;

        private String cardTemplateUrl;
        private String notes;

        // Card customization options
        @Builder.Default
        private Boolean includeQrCode = true;
        @Builder.Default
        private Boolean includeBarcode = true;
        @Builder.Default
        private Boolean includePhoto = true;
        @Builder.Default
        private String cardTheme = "DEFAULT";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardUpdateRequest {

        private StudentIdCard.Status status;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate expiryDate;

        private String notes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardFilterRequest {

        private String schoolId;
        private String studentId;
        private String classId;
        private String sectionId;
        private StudentIdCard.Status status;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate issueDateFrom;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate issueDateTo;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate expiryDateFrom;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate expiryDateTo;

        private String generatedBy;

        // Pagination
        @Min(value = 0, message = "Page number must be non-negative")
        @Builder.Default
        private Integer page = 0;

        @Min(value = 1, message = "Page size must be at least 1")
        @Max(value = 100, message = "Page size must not exceed 100")
        @Builder.Default
        private Integer size = 20;

        // Sorting
        @Builder.Default
        private String sortBy = "issueDate";
        @Builder.Default
        private String sortDirection = "DESC";

        // Search
        private String searchTerm; // Search in card number, student name
    }

    // ==================== RESPONSE DTOs ====================

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardResponse {

        private String cardId;
        private String schoolId;
        private String studentId;
        private String cardNumber;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate issueDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate expiryDate;

        private StudentIdCard.Status status;
        private String qrCode;
        private String barcode;
        private String cardTemplateUrl;
        private String generatedCardUrl;
        private String generatedBy;
        private String generatedByName;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime generatedAt;

        private String notes;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime updatedAt;

        // Student Information
        private StudentInfo student;
        private SchoolInfo school;

        // Card Status Information
        private Boolean isActive;
        private Boolean isExpired;
        private Boolean isValid;
        private Integer daysUntilExpiry;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class StudentInfo {
            private String studentId;
            private String studentCode;
            private String admissionNumber;
            private String firstName;
            private String lastName;
            private String fullName;

            @JsonFormat(pattern = "yyyy-MM-dd")
            private LocalDate dateOfBirth;

            private String gender;
            private String bloodGroup;
            private String className;
            private String sectionName;
            private String rollNumber;
            private String profileImageUrl;
            private String guardianName;
            private String guardianPhone;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public static class SchoolInfo {
            private String schoolId;
            private String schoolCode;
            private String schoolName;
            private String schoolAddress;
            private String schoolPhone;
            private String schoolEmail;
            private String schoolLogoUrl;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardSummaryResponse {

        private String cardId;
        private String cardNumber;
        private String studentName;
        private String studentCode;
        private String className;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate issueDate;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate expiryDate;

        private StudentIdCard.Status status;
        private String generatedCardUrl;
        private Boolean isValid;
        private Integer daysUntilExpiry;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardListResponse {

        private List<IdCardSummaryResponse> idCards;
        private Integer totalElements;
        private Integer totalPages;
        private Integer currentPage;
        private Integer pageSize;
        private Boolean hasNext;
        private Boolean hasPrevious;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkIdCardGenerationResponse {

        private Integer totalRequested;
        private Integer successfullyGenerated;
        private Integer failed;

        private List<IdCardResponse> generatedCards;
        private List<String> errors;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime processedAt;

        private String batchId; // For tracking bulk operations
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardTemplateResponse {

        private String templateId;
        private String templateName;
        private String templateUrl;
        private String previewUrl;
        private String description;
        private Boolean isDefault;
        private List<String> supportedFormats; // PDF, PNG, JPEG
        private IdCardDimensions dimensions;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        public static class IdCardDimensions {
            private Double width; // in mm
            private Double height; // in mm
            private String orientation; // PORTRAIT, LANDSCAPE
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardStatisticsResponse {

        private String schoolId;
        private Integer totalStudents;
        private Integer studentsWithIdCards;
        private Integer studentsWithoutIdCards;
        private Integer activeIdCards;
        private Integer expiredIdCards;
        private Integer inactiveIdCards;

        private Double idCardCoverage; // Percentage of students with ID cards

        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate lastGeneratedDate;

        private Integer cardsGeneratedThisMonth;
        private Integer cardsExpiringThisMonth;

        // Status breakdown
        private IdCardStatusBreakdown statusBreakdown;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Builder
        public static class IdCardStatusBreakdown {
            private Integer active;
            private Integer inactive;
            private Integer expired;
            private Integer lost;
            private Integer damaged;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardPrintRequest {

        @NotEmpty(message = "Card IDs list cannot be empty")
        private List<String> cardIds;

        @Builder.Default
        private String printFormat = "PDF"; // PDF, PNG, JPEG
        @Builder.Default
        private String printSize = "A4"; // A4, LETTER, CUSTOM
        @Builder.Default
        private Integer cardsPerPage = 4; // For batch printing
        @Builder.Default
        private Boolean includeCutLines = true;
        @Builder.Default
        private String printQuality = "HIGH"; // HIGH, MEDIUM, LOW
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class IdCardPrintResponse {

        private String printJobId;
        private String printFileUrl;
        private String printFormat;
        private Integer totalCards;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime generatedAt;

        private Long fileSizeBytes;
        private String downloadExpiresAt; // URL expiry time
        private List<String> cardIds; // Cards included in the print job
    }
}
