package com.parkingmanagement.auth;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.parkingmanagement.auth.dto.AuthDtos.*;
import com.parkingmanagement.auth.dto.AuthDtos.AuthResponse;
import com.parkingmanagement.auth.dto.AuthDtos.ForgotPasswordRequest;
import com.parkingmanagement.auth.dto.AuthDtos.LoginRequest;
import com.parkingmanagement.auth.dto.AuthDtos.LogoutRequest;
import com.parkingmanagement.auth.dto.AuthDtos.RefreshRequest;
import com.parkingmanagement.auth.dto.AuthDtos.RegisterRequest;
import com.parkingmanagement.auth.dto.AuthDtos.ResetPasswordRequest;
import com.parkingmanagement.auth.dto.AuthDtos.UserResponse;
import com.parkingmanagement.auth.entity.AuthToken;
import com.parkingmanagement.auth.entity.RefreshToken;
import com.parkingmanagement.auth.repository.AuthTokenRepository;
import com.parkingmanagement.auth.repository.RefreshTokenRepository;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.user.entity.Role;
import com.parkingmanagement.user.entity.User;
import com.parkingmanagement.user.repository.RoleRepository;
import com.parkingmanagement.user.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final RefreshTokenRepository refreshTokensRepository;
    private final AuthTokenRepository authTokensRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokens;
    private final long refreshTokenSeconds;

    public AuthService(UserRepository users, RoleRepository roles,
                       RefreshTokenRepository refreshTokensRepository,
                       AuthTokenRepository authTokensRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService,
                       RefreshTokenService refreshTokens,
                       @Value("${app.security.refresh-token-seconds:604800}") long refreshTokenSeconds) {
        this.users = users;
        this.roles = roles;
        this.refreshTokensRepository = refreshTokensRepository;
        this.authTokensRepository = authTokensRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokens = refreshTokens;
        this.refreshTokenSeconds = refreshTokenSeconds;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "An account already exists with this email");
        }
        Role customer = roles.findByName("CUSTOMER")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Required CUSTOMER role is missing"));
        User user = new User();
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone());
        user.setAccountStatus("PENDING_VERIFICATION");
        user.setRoles(java.util.Set.of(customer));
        user = users.save(user);
        return issueResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email()).orElseThrow(() ->
                new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            throw new ApiException(HttpStatus.LOCKED, "Account is temporarily locked");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            short attempts = (short) (user.getFailedLoginAttempts() + 1);
            user.setFailedLoginAttempts(attempts);
            if (attempts >= 5) user.setLockedUntil(Instant.now().plusSeconds(15 * 60));
            users.save(user);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!"ACTIVE".equals(user.getAccountStatus()) && !"PENDING_VERIFICATION".equals(user.getAccountStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Account is not active");
        }
        user.setFailedLoginAttempts((short) 0);
        user.setLockedUntil(null);
        users.save(user);
        return issueResponse(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String presentedHash = refreshTokens.sha256(request.refreshToken());
        RefreshToken current = refreshTokensRepository.findByTokenHash(presentedHash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

        if (current.getRevokedAt() != null || current.getExpiresAt().isBefore(Instant.now())) {
            revokeFamily(current.getFamilyId());
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid or expired");
        }

        Instant now = Instant.now();
        String replacement = refreshTokens.createToken();
        String replacementHash = refreshTokens.sha256(replacement);
        current.setRevokedAt(now);
        current.setReplacedByHash(replacementHash);

        RefreshToken next = new RefreshToken();
        next.setUser(current.getUser());
        next.setTokenHash(replacementHash);
        next.setFamilyId(current.getFamilyId());
        next.setExpiresAt(now.plusSeconds(refreshTokenSeconds));
        refreshTokensRepository.save(current);
        refreshTokensRepository.save(next);

        User user = current.getUser();
        List<String> roleNames = user.getRoles().stream().map(Role::getName).sorted().toList();
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), roleNames);
        return new AuthResponse(accessToken, replacement, jwtService.getAccessTokenSeconds(),
                new UserResponse(user.getId(), user.getEmail(), user.getFullName(), roleNames));
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        users.findByEmailIgnoreCase(request.email()).ifPresent(user -> {
            String rawToken = refreshTokens.createToken();
            AuthToken token = new AuthToken();
            token.setUser(user);
            token.setTokenHash(refreshTokens.sha256(rawToken));
            token.setTokenType("PASSWORD_RESET");
            token.setExpiresAt(Instant.now().plusSeconds(3600));
            authTokensRepository.save(token);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String hash = refreshTokens.sha256(request.token());
        AuthToken token = authTokensRepository.findByTokenHashAndTokenTypeAndUsedAtIsNull(hash, "PASSWORD_RESET")
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid or expired reset token"));
        if (token.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid or expired reset token");
        }
        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFailedLoginAttempts((short) 0);
        user.setLockedUntil(null);
        users.save(user);
        token.setUsedAt(Instant.now());
        authTokensRepository.save(token);
    }

    @Transactional
    public void logout(LogoutRequest request) {
        String hash = refreshTokens.sha256(request.refreshToken());
        refreshTokensRepository.findByTokenHash(hash).ifPresent(token -> {
            if (token.getRevokedAt() == null) token.setRevokedAt(Instant.now());
        });
    }

    private void revokeFamily(String familyId) {
        for (RefreshToken token : refreshTokensRepository.findByFamilyIdAndRevokedAtIsNull(familyId)) {
            token.setRevokedAt(Instant.now());
        }
    }

    private AuthResponse issueResponse(User user) {
        List<String> roleNames = user.getRoles().stream().map(Role::getName).sorted().toList();
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), roleNames);
        String rawRefreshToken = refreshTokens.createToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(refreshTokens.sha256(rawRefreshToken));
        refreshToken.setFamilyId(refreshTokens.familyId());
        refreshToken.setExpiresAt(Instant.now().plusSeconds(refreshTokenSeconds));
        refreshTokensRepository.save(refreshToken);
        var responseUser = new UserResponse(user.getId(), user.getEmail(), user.getFullName(), roleNames);
        return new AuthResponse(accessToken, rawRefreshToken, jwtService.getAccessTokenSeconds(), responseUser);
    }
}
