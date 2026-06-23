package com.libraryplus.authservice.dto;

public record PasswordResetOtpRequest(String email, String otp) {
}
