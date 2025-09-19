package com.laitusneo.eschool.dto.academics;

import com.laitusneo.eschool.entity.StudentSessionTransfer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

public class StudentTransferDtos {

    @Data
    public static class TransferStudentRequest {
        private String schoolId; // optional; default from token
        @NotBlank(message = "Student ID is required")
        private String studentId;
        @NotBlank(message = "From Session ID is required")
        private String fromSessionId;
        @NotBlank(message = "To Session ID is required")
        private String toSessionId;
        @NotBlank(message = "From Class ID is required")
        private String fromClassId;
        @NotBlank(message = "From Section ID is required")
        private String fromSectionId;
        @NotBlank(message = "To Class ID is required")
        private String toClassId;
        @NotBlank(message = "To Section ID is required")
        private String toSectionId;
        @NotNull(message = "Transfer type is required")
        private StudentSessionTransfer.Type type;
        private String remarks;
    }

    @Data
    public static class BulkPromotionRequest {
        private String schoolId; // optional; default from token
        @NotBlank(message = "From Session ID is required")
        private String fromSessionId;
        @NotBlank(message = "To Session ID is required")
        private String toSessionId;
        @NotBlank(message = "From Class ID is required")
        private String fromClassId;
        @NotBlank(message = "From Section ID is required")
        private String fromSectionId;
        @NotBlank(message = "To Class ID is required")
        private String toClassId;
        @NotBlank(message = "To Section ID is required")
        private String toSectionId;
        @Size(min = 1, message = "At least one student ID is required for bulk promotion")
        private List<String> studentIds;
        private String remarks;
    }

    @Data
    public static class TransferResponse {
        private String transferId;
        private String schoolId;
        private String studentId;
        private String fromSessionId;
        private String toSessionId;
        private String fromClassId;
        private String fromSectionId;
        private String toClassId;
        private String toSectionId;
        private StudentSessionTransfer.Type type;
        private String remarks;
        private String performedBy;
    }
}
