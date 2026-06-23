package com.libraryplus.authservice.service;



import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.libraryplus.authservice.client.NotificationClient;
import com.libraryplus.authservice.dto.PasswordResetConfirmRequest;
import com.libraryplus.authservice.dto.PasswordResetOtpRequest;
import com.libraryplus.authservice.dto.PasswordResetRequest;
import com.libraryplus.authservice.entity.User;
import com.libraryplus.authservice.repositry.UserRepository;
import com.libraryplus.authservice.util.JwtUtil;

@Service
public class AuthServiceImpl implements AuthService {

    public static final String DEFAULT_ADMIN_NAME = "Pratham";
    public static final String DEFAULT_ADMIN_EMAIL = "prathampartha21@gmail.com";
    public static final String DEFAULT_ADMIN_PASSWORD = "libadmin123";
    private static final int OTP_EXPIRY_MINUTES = 10;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private NotificationClient notificationClient;

    private final Map<String, OtpRecord> passwordResetOtps = new ConcurrentHashMap<>();

    @Override
    public String register(User user) {

        validateRegistration(user);

        user.setRole(normalizeRole(user.getRole()));

        userRepository.save(user);

        return "User registered successfully";
    }

    @Override
    public String login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordMatches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        return jwtUtil.generateToken(email, user.getRole());
    }

    @Override
    public void requestPasswordReset(PasswordResetRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        passwordResetOtps.put(user.getEmail(), new OtpRecord(otp, LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)));

        notificationClient.sendPasswordResetOtp(new PasswordResetOtpRequest(user.getEmail(), otp));
    }

    @Override
    public void resetPassword(PasswordResetConfirmRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        OtpRecord otpRecord = passwordResetOtps.get(user.getEmail());
        if (otpRecord == null || !otpRecord.otp().equals(request.otp()) || otpRecord.expiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }
        if (isBlank(request.newPassword())) {
            throw new IllegalArgumentException("Password is required");
        }

        user.setPassword(request.newPassword());
        userRepository.save(user);
        passwordResetOtps.remove(user.getEmail());
    }

    public void ensureDefaultAdminExists() {
        if (userRepository.findByEmail(DEFAULT_ADMIN_EMAIL).isPresent()) {
            return;
        }

        User defaultAdmin = new User();
        defaultAdmin.setUsername(DEFAULT_ADMIN_NAME);
        defaultAdmin.setEmail(DEFAULT_ADMIN_EMAIL);
        defaultAdmin.setPassword(DEFAULT_ADMIN_PASSWORD);
        defaultAdmin.setRole("ADMIN");

        userRepository.save(defaultAdmin);
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        return rawPassword.equals(storedPassword) || passwordEncoder.matches(rawPassword, storedPassword);
    }

    private void validateRegistration(User user) {
        if (isBlank(user.getUsername())) {
            throw new IllegalArgumentException("Username is required");
        }
        if (isBlank(user.getEmail()) || !user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Email must be valid");
        }
        if (isBlank(user.getPassword())) {
            throw new IllegalArgumentException("Password is required");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String normalizeRole(String role) {
        return "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "USER";
    }

    private record OtpRecord(String otp, LocalDateTime expiresAt) {
    }
}
