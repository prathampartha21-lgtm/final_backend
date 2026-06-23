package com.libraryplus.authservice.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "0123456789ABCDEF0123456789ABCDEF");
    }

    @Test
    void generateTokenCanBeParsedBackToUsername() {
        String token = jwtUtil.generateToken("reader@example.com");

        assertEquals("reader@example.com", jwtUtil.extractUsername(token));
        assertTrue(jwtUtil.validateToken(token, "reader@example.com"));
    }

    @Test
    void validateTokenReturnsFalseForDifferentUsername() {
        String token = jwtUtil.generateToken("reader@example.com");

        assertFalse(jwtUtil.validateToken(token, "other@example.com"));
    }

    @Test
    void generateTokenIncludesRoleWhenProvided() {
        String token = jwtUtil.generateToken("prathampartha21@gmail.com", "ADMIN");

        assertEquals("ADMIN", jwtUtil.extractRole(token));
    }
}
