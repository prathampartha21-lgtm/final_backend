package com.libraryplus.authservice.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.libraryplus.authservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.authservice.dto.PasswordResetRequest;
import com.libraryplus.authservice.entity.User;
import com.libraryplus.authservice.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    private AuthController authController;

    @BeforeEach
    void setUp() {
        authController = new AuthController();
        ReflectionTestUtils.setField(authController, "authService", authService);
    }

    @Test
    void registerReturnsServiceMessage() {
        User user = new User();
        when(authService.register(user)).thenReturn("User registered successfully");

        ResponseEntity<String> response = authController.register(user);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("User registered successfully", response.getBody());
        verify(authService).register(user);
    }

    @Test
    void loginReturnsTokenResponse() {
        User user = new User();
        user.setEmail("reader@example.com");
        user.setPassword("plain-password");

        when(authService.login("reader@example.com", "plain-password")).thenReturn("jwt-token");

        ResponseEntity<Map<String, String>> response = authController.login(user);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("jwt-token", response.getBody().get("token"));
    }

    @Test
    void requestPasswordResetReturnsMessage() {
        PasswordResetRequest request = new PasswordResetRequest("reader@example.com");

        ResponseEntity<String> response = authController.requestPasswordReset(request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Password reset OTP sent to email", response.getBody());
        verify(authService).requestPasswordReset(request);
    }

    @Test
    void resetPasswordReturnsMessage() {
        PasswordResetConfirmRequest request = new PasswordResetConfirmRequest(
                "reader@example.com",
                "123456",
                "new-password"
        );

        ResponseEntity<String> response = authController.resetPassword(request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Password reset successfully", response.getBody());
        verify(authService).resetPassword(request);
    }
}
