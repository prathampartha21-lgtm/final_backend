package com.libraryplus.userservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.libraryplus.userservice.client.NotificationClient;
import com.libraryplus.userservice.dto.AdminApprovalRequest;
import com.libraryplus.userservice.dto.AdminRegistrationRequestResponse;
import com.libraryplus.userservice.dto.AdminRequestNotificationRequest;
import com.libraryplus.userservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.userservice.dto.PasswordResetOtpNotificationRequest;
import com.libraryplus.userservice.dto.PasswordResetRequest;
import com.libraryplus.userservice.dto.RegisterRequest;
import com.libraryplus.userservice.entity.AdminRegistrationRequest;
import com.libraryplus.userservice.entity.User;
import com.libraryplus.userservice.repository.AdminRegistrationRequestRepository;
import com.libraryplus.userservice.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_ADMIN_NAME = "Pratham";
    private static final String DEFAULT_ADMIN_EMAIL = "prathampartha21@gmail.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "libadmin123";
    private static final String PENDING = "PENDING";
    private static final String APPROVED = "APPROVED";
    private static final int OTP_EXPIRY_MINUTES = 10;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRegistrationRequestRepository adminRequestRepository;

    @Autowired
    private NotificationClient notificationClient;

    private final Map<String, OtpRecord> passwordResetOtps = new ConcurrentHashMap<>();

    public User registerUser(RegisterRequest request) {
        validateUniqueUserDetails(request.username(), request.email());

        User user = new User();
        user.setName(request.username());
        user.setEmail(request.email());
        user.setPassword(request.password());
        user.setRole(normalizeRole(request.role()));

        return userRepository.save(user);
    }

    public AdminRegistrationRequestResponse requestAdminRegistration(RegisterRequest request) {
        validateUniqueUserDetails(request.username(), request.email());
        if (adminRequestRepository.findByEmailAndStatus(request.email(), PENDING).isPresent()) {
            throw new IllegalArgumentException("Admin request already exists for this email");
        }
        if (adminRequestRepository.findByUsernameAndStatus(request.username(), PENDING).isPresent()) {
            throw new IllegalArgumentException("Admin request already exists for this username");
        }

        AdminRegistrationRequest adminRequest = new AdminRegistrationRequest();
        adminRequest.setUsername(request.username());
        adminRequest.setEmail(request.email());
        adminRequest.setEncodedPassword(request.password());
        adminRequest.setStatus(PENDING);
        adminRequest.setRequestedAt(LocalDateTime.now());

        AdminRegistrationRequest savedRequest = adminRequestRepository.save(adminRequest);
        notificationClient.sendAdminRequest(new AdminRequestNotificationRequest(
                DEFAULT_ADMIN_EMAIL,
                savedRequest.getUsername(),
                savedRequest.getEmail()
        ));

        return AdminRegistrationRequestResponse.fromEntity(savedRequest);
    }

    public User approveAdminRegistration(Long requestId, AdminApprovalRequest request) {
        if (!DEFAULT_ADMIN_EMAIL.equals(request.approverEmail())) {
            throw new IllegalArgumentException("Only Pratham can approve admin registrations");
        }

        User defaultAdmin = userRepository.findByEmail(DEFAULT_ADMIN_EMAIL)
                .orElseThrow(() -> new RuntimeException("Default admin not found"));
        if (!"ADMIN".equals(defaultAdmin.getRole())) {
            throw new IllegalArgumentException("Approver is not an admin");
        }

        AdminRegistrationRequest adminRequest = adminRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Admin registration request not found"));
        if (!PENDING.equals(adminRequest.getStatus())) {
            throw new IllegalArgumentException("Admin registration request is not pending");
        }

        validateUniqueUserDetails(adminRequest.getUsername(), adminRequest.getEmail());

        User admin = new User();
        admin.setName(adminRequest.getUsername());
        admin.setEmail(adminRequest.getEmail());
        admin.setPassword(adminRequest.getEncodedPassword());
        admin.setRole("ADMIN");

        User savedAdmin = userRepository.save(admin);
        adminRequest.setStatus(APPROVED);
        adminRequestRepository.save(adminRequest);

        return savedAdmin;
    }

    public List<AdminRegistrationRequestResponse> getPendingAdminRequests() {
        return adminRequestRepository.findByStatus(PENDING).stream()
                .map(AdminRegistrationRequestResponse::fromEntity)
                .toList();
    }

    public void requestPasswordReset(PasswordResetRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        passwordResetOtps.put(user.getEmail(), new OtpRecord(otp, LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)));

        notificationClient.sendPasswordResetOtp(new PasswordResetOtpNotificationRequest(user.getEmail(), otp));
    }

    public void resetPassword(PasswordResetConfirmRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        OtpRecord otpRecord = passwordResetOtps.get(user.getEmail());
        if (otpRecord == null || !otpRecord.otp().equals(request.otp()) || otpRecord.expiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }

        user.setPassword(request.newPassword());
        userRepository.save(user);
        passwordResetOtps.remove(user.getEmail());
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void ensureDefaultAdminExists() {
        if (userRepository.findByEmail(DEFAULT_ADMIN_EMAIL).isPresent()) {
            return;
        }

        User defaultAdmin = new User();
        defaultAdmin.setName(DEFAULT_ADMIN_NAME);
        defaultAdmin.setEmail(DEFAULT_ADMIN_EMAIL);
        defaultAdmin.setPassword(DEFAULT_ADMIN_PASSWORD);
        defaultAdmin.setRole("ADMIN");

        userRepository.save(defaultAdmin);
    }

    private void validateUniqueUserDetails(String username, String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (userRepository.findByName(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
    }

    private String normalizeRole(String role) {
        return "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "USER";
    }

    private record OtpRecord(String otp, LocalDateTime expiresAt) {
    }
}
