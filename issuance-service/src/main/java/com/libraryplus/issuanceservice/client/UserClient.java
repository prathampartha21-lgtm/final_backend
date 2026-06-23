package com.libraryplus.issuanceservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import com.libraryplus.issuanceservice.dto.User;

@FeignClient(name = "USER-SERVICE")   // ✅ MUST MATCH EXACTLY
public interface UserClient {

    @GetMapping("/users/internal/email/{email}")
    User getUserByEmail(@PathVariable String email);
}