package com.laitusneo.eschool.dto;

import com.laitusneo.eschool.user.Role;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private Role role; // Optional: if not provided, defaults to PLATFORM_ADMIN
}