package com.laitusneo.eschool.dto.academics;

import com.laitusneo.eschool.entity.AcademicSession;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

public class SessionDtos {

    @Data
    public static class CreateSessionRequest {
        private String schoolId; // optional; default from token
        @NotBlank(message = "Session code is required")
        private String sessionCode;
        @NotBlank(message = "Session name is required")
        private String name;
        @NotNull(message = "Start date is required")
        private LocalDate startDate;
        @NotNull(message = "End date is required")
        private LocalDate endDate;
    }

    @Data
    public static class UpdateSessionRequest {
        @NotBlank(message = "Session name is required")
        private String name;
        @NotNull(message = "Start date is required")
        private LocalDate startDate;
        @NotNull(message = "End date is required")
        private LocalDate endDate;
        @NotNull(message = "Status is required")
        private AcademicSession.Status status;
    }

    @Data
    public static class SessionResponse {
        private String sessionId;
        private String schoolId;
        private String sessionCode;
        private String name;
        private LocalDate startDate;
        private LocalDate endDate;
        private AcademicSession.Status status;
    }
}
