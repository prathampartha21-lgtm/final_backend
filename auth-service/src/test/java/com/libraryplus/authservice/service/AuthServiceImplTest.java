package com.libraryplus.authservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.libraryplus.authservice.client.NotificationClient;
import com.libraryplus.authservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.authservice.dto.PasswordResetOtpRequest;
import com.libraryplus.authservice.dto.PasswordResetRequest;
import com.libraryplus.authservice.entity.User;
import com.libraryplus.authservice.repositry.UserRepository;
import com.libraryplus.authservice.util.JwtUtil;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerValidUserStoresPlainPasswordAndSavesAsUser() {
        User user = user("Reader", "reader@example.com", "plain-password");

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("Reader")).thenReturn(Optional.empty());

        String message = authService.register(user);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertEquals("User registered successfully", message);
        assertEquals("USER", captor.getValue().getRole());
        assertEquals("plain-password", captor.getValue().getPassword());
    }

    @Test
    void registerValidAdminSavesAsAdmin() {
        User user = user("Admin", "admin@example.com", "plain-password");
        user.setRole("ADMIN");

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("Admin")).thenReturn(Optional.empty());

        String message = authService.register(user);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertEquals("User registered successfully", message);
        assertEquals("ADMIN", captor.getValue().getRole());
    }

    @Test
    void registerRejectsBlankUsername() {
        User user = user(" ", "reader@example.com", "plain-password");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> authService.register(user));

        assertEquals("Username is required", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerRejectsInvalidEmail() {
        User user = user("Reader", "not-an-email", "plain-password");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> authService.register(user));

        assertEquals("Email must be valid", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerRejectsBlankPassword() {
        User user = user("Reader", "reader@example.com", "");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> authService.register(user));

        assertEquals("Password is required", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        User user = user("Reader", "reader@example.com", "plain-password");

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> authService.register(user));

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerRejectsDuplicateUsername() {
        User user = user("Reader", "reader@example.com", "plain-password");

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("Reader")).thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> authService.register(user));

        assertEquals("Username already exists", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginReturnsJwtForMatchingPassword() {
        User user = user("Reader", "reader@example.com", "encoded-password");

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("plain-password", "encoded-password")).thenReturn(true);
        when(jwtUtil.generateToken("reader@example.com", user.getRole())).thenReturn("jwt-token");

        String token = authService.login("reader@example.com", "plain-password");

        assertEquals("jwt-token", token);
    }

    @Test
    void loginRejectsUnknownEmail() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> authService.login("missing@example.com", "plain-password"));
    }

    @Test
    void loginRejectsWrongPassword() {
        User user = user("Reader", "reader@example.com", "encoded-password");

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authService.login("reader@example.com", "wrong-password"));
    }

    @Test
    void requestPasswordResetSendsOtpToUserEmail() {
        User user = user("Reader", "reader@example.com", "encoded-password");
        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(user));

        authService.requestPasswordReset(new PasswordResetRequest("reader@example.com"));

        ArgumentCaptor<PasswordResetOtpRequest> otpCaptor = ArgumentCaptor.forClass(PasswordResetOtpRequest.class);
        verify(notificationClient).sendPasswordResetOtp(otpCaptor.capture());

        assertEquals("reader@example.com", otpCaptor.getValue().email());
        assertEquals(6, otpCaptor.getValue().otp().length());
    }

    @Test
    void resetPasswordUsesEmailOtpAndStoresPlainPassword() {
        User user = user("Reader", "reader@example.com", "old-hash");
        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(user));

        authService.requestPasswordReset(new PasswordResetRequest("reader@example.com"));

        ArgumentCaptor<PasswordResetOtpRequest> otpCaptor = ArgumentCaptor.forClass(PasswordResetOtpRequest.class);
        verify(notificationClient).sendPasswordResetOtp(otpCaptor.capture());

        authService.resetPassword(new PasswordResetConfirmRequest(
                "reader@example.com",
                otpCaptor.getValue().otp(),
                "new-password"
        ));

        assertEquals("new-password", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void resetPasswordRejectsInvalidOtp() {
        User user = user("Reader", "reader@example.com", "old-hash");
        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(user));

        authService.requestPasswordReset(new PasswordResetRequest("reader@example.com"));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                authService.resetPassword(new PasswordResetConfirmRequest(
                        "reader@example.com",
                        "000000",
                        "new-password"
                ))
        );

        assertEquals("Invalid or expired OTP", exception.getMessage());
        verify(userRepository, never()).save(user);
    }

    @Test
    void ensureDefaultAdminExistsDoesNothingWhenAlreadyPresent() {
        when(userRepository.findByEmail(AuthServiceImpl.DEFAULT_ADMIN_EMAIL)).thenReturn(Optional.of(new User()));

        authService.ensureDefaultAdminExists();

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void ensureDefaultAdminExistsCreatesAdminWhenMissing() {
        when(userRepository.findByEmail(AuthServiceImpl.DEFAULT_ADMIN_EMAIL)).thenReturn(Optional.empty());

        authService.ensureDefaultAdminExists();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertEquals(AuthServiceImpl.DEFAULT_ADMIN_NAME, captor.getValue().getUsername());
        assertEquals(AuthServiceImpl.DEFAULT_ADMIN_EMAIL, captor.getValue().getEmail());
        assertEquals(AuthServiceImpl.DEFAULT_ADMIN_PASSWORD, captor.getValue().getPassword());
        assertEquals("ADMIN", captor.getValue().getRole());
    }

    private User user(String username, String email, String password) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        return user;
    }
}
