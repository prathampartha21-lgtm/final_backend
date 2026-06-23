package com.libraryplus.userservice.client;

import com.libraryplus.userservice.dto.PasswordResetOtpNotificationRequest;
import com.libraryplus.userservice.dto.AdminRequestNotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "NOTIFICATION-SERVICE")
public interface NotificationClient {

    @PostMapping("/notify/password-reset")
    String sendPasswordResetOtp(@RequestBody PasswordResetOtpNotificationRequest request);

    @PostMapping("/notify/admin-request")
    String sendAdminRequest(@RequestBody AdminRequestNotificationRequest request);
}
