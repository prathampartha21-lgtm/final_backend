package com.libraryplus.authservice.dto;

public record PasswordResetConfirmRequest(String email, String otp, String newPassword) {
}
