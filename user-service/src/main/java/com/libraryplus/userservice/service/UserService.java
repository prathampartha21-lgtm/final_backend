package com.libraryplus.userservice.service;

import java.util.List;

import com.libraryplus.userservice.dto.AdminApprovalRequest;
import com.libraryplus.userservice.dto.AdminRegistrationRequestResponse;
import com.libraryplus.userservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.userservice.dto.PasswordResetRequest;
import com.libraryplus.userservice.dto.RegisterRequest;
import com.libraryplus.userservice.entity.User;

public interface UserService {
    User registerUser(RegisterRequest request);
    AdminRegistrationRequestResponse requestAdminRegistration(RegisterRequest request);
    User approveAdminRegistration(Long requestId, AdminApprovalRequest request);
    List<AdminRegistrationRequestResponse> getPendingAdminRequests();
    void requestPasswordReset(PasswordResetRequest request);
    void resetPassword(PasswordResetConfirmRequest request);
    User findByEmail(String email);
    List<User> getAllUsers();
}
