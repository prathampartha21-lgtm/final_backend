package com.libraryplus.userservice.dto;

public record PasswordResetOtpNotificationRequest(String email, String otp) {
}
