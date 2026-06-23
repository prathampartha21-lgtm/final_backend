package com.libraryplus.userservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.libraryplus.userservice.client.NotificationClient;
import com.libraryplus.userservice.dto.AdminApprovalRequest;
import com.libraryplus.userservice.dto.AdminRequestNotificationRequest;
import com.libraryplus.userservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.userservice.dto.PasswordResetOtpNotificationRequest;
import com.libraryplus.userservice.dto.PasswordResetRequest;
import com.libraryplus.userservice.dto.RegisterRequest;
import com.libraryplus.userservice.entity.AdminRegistrationRequest;
import com.libraryplus.userservice.entity.User;
import com.libraryplus.userservice.repository.AdminRegistrationRequestRepository;
import com.libraryplus.userservice.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AdminRegistrationRequestRepository adminRequestRepository;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerUserStoresPlainPasswordAndDefaultsRole() {
        RegisterRequest request = new RegisterRequest("Reader", "reader@example.com", "library-pass", null);

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByName("Reader")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.registerUser(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertEquals("USER", savedUser.getRole());
        assertEquals("Reader", savedUser.getName());
        assertEquals("library-pass", savedUser.getPassword());
        assertEquals("USER", captor.getValue().getRole());
    }

    @Test
    void registerUserRejectsDuplicateEmail() {
        User existingUser = new User();
        existingUser.setEmail("reader@example.com");

        RegisterRequest request = new RegisterRequest("Reader", "reader@example.com", "library-pass", null);

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(existingUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.registerUser(request));

        assertEquals("Email already exists", exception.getMessage());
    }

    @Test
    void registerUserRejectsDuplicateUsername() {
        User existingUser = new User();
        existingUser.setName("Reader");

        RegisterRequest request = new RegisterRequest("Reader", "reader@example.com", "library-pass", null);

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByName("Reader")).thenReturn(Optional.of(existingUser));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> userService.registerUser(request));

        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    void requestAdminRegistrationCreatesPendingRequestAndNotifiesDefaultAdmin() {
        RegisterRequest request = new RegisterRequest("Admin", "admin@example.com", "admin-pass", "ADMIN");

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByName("Admin")).thenReturn(Optional.empty());
        when(adminRequestRepository.findByEmailAndStatus("admin@example.com", "PENDING")).thenReturn(Optional.empty());
        when(adminRequestRepository.findByUsernameAndStatus("Admin", "PENDING")).thenReturn(Optional.empty());
        when(adminRequestRepository.save(any(AdminRegistrationRequest.class))).thenAnswer(invocation -> {
            AdminRegistrationRequest saved = invocation.getArgument(0);
            return saved;
        });

        userService.requestAdminRegistration(request);

        verify(adminRequestRepository).save(any(AdminRegistrationRequest.class));
        verify(notificationClient).sendAdminRequest(new AdminRequestNotificationRequest(
                "prathampartha21@gmail.com",
                "Admin",
                "admin@example.com"
        ));
    }

    @Test
    void approveAdminRegistrationCreatesAdminOnlyWhenPrathamApproves() {
        User defaultAdmin = new User();
        defaultAdmin.setEmail("prathampartha21@gmail.com");
        defaultAdmin.setRole("ADMIN");

        AdminRegistrationRequest pendingRequest = new AdminRegistrationRequest();
        pendingRequest.setUsername("Admin");
        pendingRequest.setEmail("admin@example.com");
        pendingRequest.setEncodedPassword("encoded-password");
        pendingRequest.setStatus("PENDING");

        when(userRepository.findByEmail("prathampartha21@gmail.com")).thenReturn(Optional.of(defaultAdmin));
        when(adminRequestRepository.findById(1L)).thenReturn(Optional.of(pendingRequest));
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByName("Admin")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User savedAdmin = userService.approveAdminRegistration(1L, new AdminApprovalRequest("prathampartha21@gmail.com"));

        assertEquals("ADMIN", savedAdmin.getRole());
        assertEquals("APPROVED", pendingRequest.getStatus());
        verify(adminRequestRepository).save(pendingRequest);
    }

    @Test
    void approveAdminRegistrationRejectsNonPrathamApprover() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.approveAdminRegistration(1L, new AdminApprovalRequest("other@example.com"))
        );

        assertEquals("Only Pratham can approve admin registrations", exception.getMessage());
    }

    @Test
    void resetPasswordUsesEmailOtpAndStoresPlainPassword() {
        User user = new User();
        user.setEmail("reader@example.com");
        user.setPassword("old-hash");

        when(userRepository.findByEmail("reader@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.requestPasswordReset(new PasswordResetRequest("reader@example.com"));

        ArgumentCaptor<PasswordResetOtpNotificationRequest> otpCaptor =
                ArgumentCaptor.forClass(PasswordResetOtpNotificationRequest.class);
        verify(notificationClient).sendPasswordResetOtp(otpCaptor.capture());

        userService.resetPassword(new PasswordResetConfirmRequest("reader@example.com", otpCaptor.getValue().otp(), "new-password"));

        verify(userRepository).save(user);
        assertEquals("new-password", user.getPassword());
    }
}
