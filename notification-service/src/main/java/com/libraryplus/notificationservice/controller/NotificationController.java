package com.libraryplus.notificationservice.controller;

import com.libraryplus.notificationservice.dto.IssueNotificationRequest;
import com.libraryplus.notificationservice.dto.PasswordResetOtpRequest;
import com.libraryplus.notificationservice.dto.ReturnNotificationRequest;
import com.libraryplus.notificationservice.dto.AdminRequestNotificationRequest;
import com.libraryplus.notificationservice.service.EmailServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notify")
public class NotificationController {

    @Autowired
    private EmailServiceImpl emailService;

    @PostMapping("/issue")
    public String sendIssueMail(@RequestBody IssueNotificationRequest request) {

        emailService.sendEmail(
                request.email(),
                "Book Issued",
                "Your book '" + request.book() + "' has been issued."
        );

        return "Email sent for issue";
    }

    @PostMapping("/return")
    public String sendReturnMail(@RequestBody ReturnNotificationRequest request) {
        String body = "You returned '" + request.book() + "'.";

        if (hasNonZeroPenalty(request.penalty())) {
            body += " Penalty amount: " + request.penalty();
        }

        emailService.sendEmail(
                request.email(),
                "Book Returned",
                body
        );

        return "Email sent for return";
    }

    @PostMapping("/password-reset")
    public String sendPasswordResetOtp(@RequestBody PasswordResetOtpRequest request) {

        emailService.sendEmail(
                request.email(),
                "Password Reset OTP",
                "Your password reset OTP is " + request.otp() + ". It expires in 10 minutes."
        );

        return "Password reset OTP sent";
    }

    @PostMapping("/admin-request")
    public String sendAdminRequest(@RequestBody AdminRequestNotificationRequest request) {

        emailService.sendEmail(
                request.adminEmail(),
                "New Admin Registration Request",
                request.requestedUsername() + " (" + request.requestedEmail() + ") wants to register as an admin."
        );

        return "Admin request sent";
    }

    private boolean hasNonZeroPenalty(String penalty) {
        if (penalty == null || penalty.isBlank()) {
            return false;
        }

        String amount = penalty.replaceAll("[^0-9]", "");
        return !amount.isBlank() && Integer.parseInt(amount) > 0;
    }
}
