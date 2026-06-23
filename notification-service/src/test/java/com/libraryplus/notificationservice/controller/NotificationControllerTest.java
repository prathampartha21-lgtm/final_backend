package com.libraryplus.notificationservice.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.libraryplus.notificationservice.dto.IssueNotificationRequest;
import com.libraryplus.notificationservice.dto.PasswordResetOtpRequest;
import com.libraryplus.notificationservice.dto.ReturnNotificationRequest;
import com.libraryplus.notificationservice.dto.AdminRequestNotificationRequest;
import com.libraryplus.notificationservice.service.EmailServiceImpl;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private EmailServiceImpl emailService;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    void sendIssueMailDelegatesToEmailService() {
        String response = notificationController.sendIssueMail(new IssueNotificationRequest("reader@example.com", "Clean Code"));

        assertEquals("Email sent for issue", response);
        verify(emailService).sendEmail(
                startsWith("reader@example.com"),
                startsWith("Book Issued"),
                contains("Clean Code"));
    }

    @Test
    void sendReturnMailIncludesPenaltyWhenAmountIsNonZero() {
        String response = notificationController.sendReturnMail(new ReturnNotificationRequest("reader@example.com", "Clean Code", "Penalty = 20"));

        assertEquals("Email sent for return", response);
        verify(emailService).sendEmail(
                startsWith("reader@example.com"),
                startsWith("Book Returned"),
                contains("Penalty = 20"));
    }

    @Test
    void sendReturnMailSkipsPenaltyWhenAmountIsZero() {
        String response = notificationController.sendReturnMail(new ReturnNotificationRequest("reader@example.com", "Clean Code", "Penalty = 0"));

        assertEquals("Email sent for return", response);
        verify(emailService).sendEmail(
                eq("reader@example.com"),
                eq("Book Returned"),
                argThat(body -> body.contains("Clean Code") && !body.contains("Penalty")));
    }

    @Test
    void sendPasswordResetOtpDelegatesToEmailService() {
        String response = notificationController.sendPasswordResetOtp(new PasswordResetOtpRequest("reader@example.com", "123456"));

        assertEquals("Password reset OTP sent", response);
        verify(emailService).sendEmail(
                eq("reader@example.com"),
                eq("Password Reset OTP"),
                contains("123456"));
    }

    @Test
    void sendAdminRequestDelegatesToEmailService() {
        String response = notificationController.sendAdminRequest(new AdminRequestNotificationRequest(
                "prathampartha21@gmail.com",
                "Admin",
                "admin@example.com"
        ));

        assertEquals("Admin request sent", response);
        verify(emailService).sendEmail(
                eq("prathampartha21@gmail.com"),
                eq("New Admin Registration Request"),
                contains("admin@example.com"));
    }
}
