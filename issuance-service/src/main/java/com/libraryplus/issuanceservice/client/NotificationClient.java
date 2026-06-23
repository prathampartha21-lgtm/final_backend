package com.libraryplus.issuanceservice.client;

import com.libraryplus.issuanceservice.dto.NotificationIssueRequest;
import com.libraryplus.issuanceservice.dto.NotificationReturnRequest;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "NOTIFICATION-SERVICE")
public interface NotificationClient {

    @PostMapping("/notify/issue")
    String sendIssue(@RequestBody NotificationIssueRequest request);

    @PostMapping("/notify/return")
    String sendReturn(@RequestBody NotificationReturnRequest request);
}
