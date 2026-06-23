package com.libraryplus.userservice.controller;

import com.libraryplus.userservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.userservice.dto.PasswordResetRequest;
import com.libraryplus.userservice.dto.RegisterRequest;
import com.libraryplus.userservice.dto.UserResponse;
import com.libraryplus.userservice.dto.AdminApprovalRequest;
import com.libraryplus.userservice.dto.AdminRegistrationRequestResponse;
import com.libraryplus.userservice.entity.User;
import com.libraryplus.userservice.repository.UserRepository;
import com.libraryplus.userservice.service.UserServiceImpl;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
    }

    @PostMapping("/admin/register-request")
    public ResponseEntity<AdminRegistrationRequestResponse> requestAdminRegistration(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.requestAdminRegistration(request));
    }

    @GetMapping("/admin/register-requests")
    public List<AdminRegistrationRequestResponse> getPendingAdminRequests() {
        return userService.getPendingAdminRequests();
    }

    @PostMapping("/admin/register-requests/{requestId}/approve")
    public ResponseEntity<String> approveAdminRegistration(
            @PathVariable Long requestId,
            @Valid @RequestBody AdminApprovalRequest request) {

        userService.approveAdminRegistration(requestId, request);
        return ResponseEntity.ok("Admin registered successfully");
    }

    @PostMapping("/password-reset/request")
    public ResponseEntity<String> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        userService.requestPasswordReset(request);
        return ResponseEntity.ok("Password reset OTP sent to email");
    }

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody PasswordResetConfirmRequest request) {
        userService.resetPassword(request);
        return ResponseEntity.ok("Password reset successfully");
    }

    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAllUsers().stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @GetMapping("/{email}")
    public UserResponse getByEmail(@PathVariable String email) {
        User user = userService.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        return UserResponse.fromEntity(user);
    }

    @GetMapping("/internal/email/{email}")
    public User getUserByEmail(@PathVariable String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
