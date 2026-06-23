package com.libraryplus.authservice.repositry;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libraryplus.authservice.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
}
