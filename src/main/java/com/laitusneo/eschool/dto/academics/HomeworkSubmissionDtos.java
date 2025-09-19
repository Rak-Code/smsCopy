package com.laitusneo.eschool.dto.academics;

import com.laitusneo.eschool.entity.HomeworkSubmission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class HomeworkSubmissionDtos {

    @Data
    public static class SubmitHomeworkRequest {
        private String schoolId; // optional; default from token
        @NotBlank(message = "Homework ID is required")
        private String homeworkId;
        @NotBlank(message = "Student ID is required")
        private String studentId;
        private String attachmentUrl; // mock URL for now
        private String notes;
    }

    @Data
    public static class ReviewSubmissionRequest {
        @NotBlank(message = "Grade is required")
        private String grade;
        private String feedback;
        @NotNull(message = "Status is required")
        private HomeworkSubmission.Status status; // REVIEWED/REJECTED
    }

    @Data
    public static class HomeworkSubmissionResponse {
        private String submissionId;
        private String schoolId;
        private String homeworkId;
        private String studentId;
        private String attachmentUrl;
        private String notes;
        private HomeworkSubmission.Status status;
        private String gradedBy;
        private String grade;
        private String feedback;
    }
}
