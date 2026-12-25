package com.parkingmanagement.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.parkingmanagement.auth.dto.AuthDtos.*;
import com.parkingmanagement.auth.dto.AuthDtos.AuthResponse;
import com.parkingmanagement.auth.dto.AuthDtos.ForgotPasswordRequest;
import com.parkingmanagement.auth.dto.AuthDtos.LoginRequest;
import com.parkingmanagement.auth.dto.AuthDtos.LogoutRequest;
import com.parkingmanagement.auth.dto.AuthDtos.RefreshRequest;
import com.parkingmanagement.auth.dto.AuthDtos.RegisterRequest;
import com.parkingmanagement.auth.dto.AuthDtos.ResetPasswordRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) { return authService.login(request); }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) { return authService.refresh(request); }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request); return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request); return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request); return ResponseEntity.noContent().build();
    }
}
