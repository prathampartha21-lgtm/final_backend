package com.libraryplus.issuanceservice.client;

import com.libraryplus.issuanceservice.dto.PenaltyRequest;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PENALTY-SERVICE")
public interface PenaltyClient {

    @PostMapping("/penalty")
    String getPenalty(@RequestBody PenaltyRequest request);
}
