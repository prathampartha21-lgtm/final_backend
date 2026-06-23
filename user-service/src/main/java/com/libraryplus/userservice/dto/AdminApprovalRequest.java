package com.libraryplus.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AdminApprovalRequest(
        @NotBlank(message = "Approver email is required")
        @Email(message = "Approver email must be valid")
        String approverEmail
) {
}
