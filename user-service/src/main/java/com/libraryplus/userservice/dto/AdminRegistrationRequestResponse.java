package com.libraryplus.userservice.dto;

import java.time.LocalDateTime;

import com.libraryplus.userservice.entity.AdminRegistrationRequest;

public class AdminRegistrationRequestResponse {

    private Long id;
    private String username;
    private String email;
    private String status;
    private LocalDateTime requestedAt;

    public static AdminRegistrationRequestResponse fromEntity(AdminRegistrationRequest request) {
        AdminRegistrationRequestResponse response = new AdminRegistrationRequestResponse();
        response.setId(request.getId());
        response.setUsername(request.getUsername());
        response.setEmail(request.getEmail());
        response.setStatus(request.getStatus());
        response.setRequestedAt(request.getRequestedAt());
        return response;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
}
