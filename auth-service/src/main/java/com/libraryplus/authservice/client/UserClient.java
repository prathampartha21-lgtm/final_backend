package com.libraryplus.authservice.client;

import com.libraryplus.authservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "USER-SERVICE")
public interface UserClient {

    @PostMapping("/users/register")
    void registerUser(@RequestBody UserDTO user);

    @GetMapping("/users/internal/email/{email}")
    UserDTO getUserByEmail(@PathVariable String email);
}
