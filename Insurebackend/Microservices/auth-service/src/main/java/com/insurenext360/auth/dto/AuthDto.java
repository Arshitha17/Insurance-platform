package com.insurenext360.auth.dto;

import com.insurenext360.auth.entity.User;
import jakarta.validation.constraints.*;
import lombok.*;

public class AuthDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;
    }

    // Self-registration — Policyholders only
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisterRequest {
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50)
        private String username;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Full name is required")
        private String fullName;

        private String phone;
    }

    // Admin appoints staff — no password field (system generates it)
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AppointStaffRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        private String phone;

        // Email is optional — stored for contact purposes
        private String email;

        @NotNull(message = "Role is required")
        private User.Role role;

        // Optional — if blank, system auto-generates username like AGENT1001
        private String preferredUsername;
    }

    // Response returned to Admin after appointing staff — shown ONCE
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StaffCredentialsResponse {
        private Long userId;
        private String username;
        private String temporaryPassword;
        private String fullName;
        private String role;
        private String accountStatus;
        private String tempPasswordExpiresAt;
        private String message;
        private String adminNote;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuthResponse {
        private String token;
        private String username;
        private String role;
        private String fullName;
        private String email;
        private String phone;
        private Long userId;
        private String accountStatus;
        // When true, frontend must redirect to /change-password immediately
        private boolean mustChangePassword;
        private String message;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserResponse {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private String phone;
        private String role;
        private boolean enabled;
        private String accountStatus;
        private boolean mustChangePassword;
        private String createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangePasswordRequest {
        @NotBlank
        private String oldPassword;

        @NotBlank
        @Size(min = 6, message = "New password must be at least 6 characters")
        private String newPassword;
    }

    // Kept for backward compatibility with Admin creating policyholders
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AppointAgentRequest {
        @NotBlank private String username;
        @NotBlank @Size(min = 6) private String password;
        private String email;
        @NotBlank private String fullName;
        private String phone;
        private User.Role role;
    }
}
