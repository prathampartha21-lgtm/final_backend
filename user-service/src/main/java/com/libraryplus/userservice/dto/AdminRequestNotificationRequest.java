package com.libraryplus.userservice.dto;

public record AdminRequestNotificationRequest(String adminEmail, String requestedUsername, String requestedEmail) {
}
