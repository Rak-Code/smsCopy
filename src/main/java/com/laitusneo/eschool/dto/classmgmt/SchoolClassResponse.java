package com.laitusneo.eschool.dto.classmgmt;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolClassResponse {
    private String classId;
    private String schoolId;
    private String sessionId;
    private String name;
    private String code;
    private Integer capacity;
    private String description;
    private String status;
}


