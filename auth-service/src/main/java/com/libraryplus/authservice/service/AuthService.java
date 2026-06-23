package com.libraryplus.authservice.service;

import com.libraryplus.authservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.authservice.dto.PasswordResetRequest;
import com.libraryplus.authservice.entity.User;

public interface AuthService {
    String register(User user);
    String login(String username, String password);
    void requestPasswordReset(PasswordResetRequest request);
    void resetPassword(PasswordResetConfirmRequest request);
}
