package com.parkingmanagement.user;

import com.parkingmanagement.auth.CurrentUserService;
import com.parkingmanagement.auth.dto.AuthDtos.ChangePasswordRequest;
import com.parkingmanagement.auth.dto.AuthDtos.UserResponse;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.user.entity.User;
import com.parkingmanagement.user.repository.UserRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final CurrentUserService currentUsers;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserController(CurrentUserService currentUsers, UserRepository users, PasswordEncoder passwordEncoder) {
        this.currentUsers = currentUsers;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        User user = currentUsers.get(authentication);
        List<String> roles = user.getRoles().stream().map(role -> role.getName()).sorted().toList();
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), roles);
    }

    @PostMapping("/me/change-password")
    public void changePassword(Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {
        User user = currentUsers.get(authentication);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        users.save(user);
    }
}
