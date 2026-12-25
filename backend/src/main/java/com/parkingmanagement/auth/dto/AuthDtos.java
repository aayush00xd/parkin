package com.parkingmanagement.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record RegisterRequest(@Email @NotBlank String email, @NotBlank @Size(min = 8, max = 100) String password, @NotBlank @Size(max = 160) String fullName, @Size(max = 32) String phone) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record ForgotPasswordRequest(@Email @NotBlank String email) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min = 8, max = 100) String password) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min = 8, max = 100) String newPassword) {}
    public record LogoutRequest(@NotBlank String refreshToken) {}
    public record AuthResponse(String accessToken, String refreshToken, long expiresInSeconds, UserResponse user) {}
    public record UserResponse(Long id, String email, String fullName, java.util.List<String> roles) {}
}
