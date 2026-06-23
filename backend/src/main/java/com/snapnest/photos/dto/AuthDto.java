package com.snapnest.photos.dto;

import com.snapnest.photos.entity.Role;
import com.snapnest.photos.entity.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class AuthDto {

    public record RegisterRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8) String password
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            UserResponse user
    ) {
        public static TokenResponse of(String access, String refresh, UserResponse user) {
            return new TokenResponse(access, refresh, "Bearer", user);
        }
    }

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record ForgotPasswordRequest(@NotBlank @Email String email) {}

    public record ResetPasswordRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 8) String newPassword
    ) {}

    public record UserResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            Role role,
            UserStatus status,
            Long storageUsed,
            Long storageQuota,
            LocalDateTime createdAt
    ) {}
}
