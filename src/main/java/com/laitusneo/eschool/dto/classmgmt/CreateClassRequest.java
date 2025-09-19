package com.laitusneo.eschool.dto.classmgmt;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateClassRequest {

    @NotBlank
    private String sessionId;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 20)
    private String code;

    @Min(1)
    @Max(200)
    private Integer capacity;

    @Size(max = 500)
    private String description;
}


