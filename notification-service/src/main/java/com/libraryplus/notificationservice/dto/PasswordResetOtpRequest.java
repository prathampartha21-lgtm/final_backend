package com.libraryplus.notificationservice.dto;

public record PasswordResetOtpRequest(String email, String otp) {
}
