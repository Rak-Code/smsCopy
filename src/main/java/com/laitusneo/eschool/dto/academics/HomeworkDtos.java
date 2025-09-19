package com.laitusneo.eschool.dto.academics;

import com.laitusneo.eschool.entity.Homework;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

public class HomeworkDtos {

    @Data
    public static class AssignHomeworkRequest {
        private String schoolId; // optional; default from token
        @NotBlank(message = "Session ID is required")
        private String sessionId;
        @NotBlank(message = "Class ID is required")
        private String classId;
        @NotBlank(message = "Section ID is required")
        private String sectionId;
        @NotBlank(message = "Subject ID is required")
        private String subjectId;
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        @NotNull(message = "Due date is required")
        private LocalDate dueDate;
    }

    @Data
    public static class UpdateHomeworkRequest {
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        @NotNull(message = "Due date is required")
        private LocalDate dueDate;
        @NotNull(message = "Status is required")
        private Homework.Status status;
    }

    @Data
    public static class HomeworkResponse {
        private String homeworkId;
        private String schoolId;
        private String sessionId;
        private String classId;
        private String sectionId;
        private String subjectId;
        private String teacherId;
        private String title;
        private String description;
        private LocalDate dueDate;
        private Homework.Status status;
    }
}
