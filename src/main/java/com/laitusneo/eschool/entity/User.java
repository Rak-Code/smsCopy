package com.laitusneo.eschool.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users")
public class User {

    @Id
    @Column(name = "user_id", updatable = false, nullable = false, length = 32)
    private String userId;

    @NotBlank(message = "School ID is required")
    @Column(name = "school_id", nullable = false, length = 32)
    private String schoolId;

    @NotBlank(message = "Username is required")
    @Size(max = 100, message = "Username must not exceed 100 characters")
    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    @Column(name = "email", nullable = false)
    private String email;

    @NotBlank(message = "Password hash is required")
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @NotBlank(message = "Salt is required")
    @Column(name = "salt", nullable = false, length = 128)
    private String salt;

    @NotNull(message = "Role is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Column(name = "permissions", columnDefinition = "json")
    private String permissions;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.PENDING_VERIFICATION;

    @Builder.Default
    @Column(name = "failed_login_attempts", columnDefinition = "tinyint unsigned")
    private Integer failedLoginAttempts = 0;

    @Column(name = "last_failed_login")
    private LocalDateTime lastFailedLogin;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Column(name = "password_reset_token", length = 128)
    private String passwordResetToken;

    @Column(name = "password_reset_expires")
    private LocalDateTime passwordResetExpires;

    @Column(name = "email_verification_token", length = 128)
    private String emailVerificationToken;

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    @Builder.Default
    @Column(name = "must_change_password")
    private Boolean mustChangePassword = false;

    @Builder.Default
    @Column(name = "two_factor_enabled")
    private Boolean twoFactorEnabled = false;

    @Column(name = "two_factor_secret", length = 32)
    private String twoFactorSecret;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Additional fields for user profile (you might want to create a separate UserProfile entity)
    @Transient
    private String firstName;

    @Transient
    private String lastName;

    @Transient
    private String phoneNumber;

    @Transient
    private String department;

    public enum Role {
        SCHOOL_ADMIN,
        TEACHER,
        STUDENT,
        PARENT,
        STAFF,
        LIBRARIAN,
        ACCOUNTANT
    }

    public enum Status {
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        PENDING_VERIFICATION
    }

    @PrePersist
    private void ensureId() {
        if (this.userId == null || this.userId.isEmpty()) {
            // Generate 32-char UUID without dashes to match varchar(32)
            this.userId = UUID.randomUUID().toString().replace("-", "");
        }
        if (this.passwordChangedAt == null) {
            this.passwordChangedAt = LocalDateTime.now();
        }
    }

    // Convenience methods
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return username;
    }

    public boolean isSchoolAdmin() {
        return Role.SCHOOL_ADMIN.equals(this.role);
    }

    public boolean isActive() {
        return Status.ACTIVE.equals(this.status);
    }

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }
}