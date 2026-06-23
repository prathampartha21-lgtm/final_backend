package com.libraryplus.notificationservice.dto;

public record AdminRequestNotificationRequest(String adminEmail, String requestedUsername, String requestedEmail) {
}
