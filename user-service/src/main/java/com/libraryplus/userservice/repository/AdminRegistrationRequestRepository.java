package com.libraryplus.userservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libraryplus.userservice.entity.AdminRegistrationRequest;

public interface AdminRegistrationRequestRepository extends JpaRepository<AdminRegistrationRequest, Long> {
    List<AdminRegistrationRequest> findByStatus(String status);
    Optional<AdminRegistrationRequest> findByEmailAndStatus(String email, String status);
    Optional<AdminRegistrationRequest> findByUsernameAndStatus(String username, String status);
}
