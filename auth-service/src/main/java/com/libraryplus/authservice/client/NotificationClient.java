package com.libraryplus.authservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.libraryplus.authservice.dto.PasswordResetOtpRequest;

@FeignClient(name = "NOTIFICATION-SERVICE")
public interface NotificationClient {

    @PostMapping("/notify/password-reset")
    String sendPasswordResetOtp(@RequestBody PasswordResetOtpRequest request);
}
