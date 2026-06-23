package com.libraryplus.authservice.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.libraryplus.authservice.entity.User;

class AuthDtoAndEntityTest {

    @Test
    void loginRequestStoresEmailAndPassword() {
        LoginRequest request = new LoginRequest();

        request.setEmail("reader@example.com");
        request.setPassword("plain-password");

        assertEquals("reader@example.com", request.getEmail());
        assertEquals("plain-password", request.getPassword());
    }

    @Test
    void userDtoStoresAllFields() {
        UserDTO dto = new UserDTO();

        dto.setId(10L);
        dto.setName("Reader");
        dto.setEmail("reader@example.com");
        dto.setPassword("plain-password");
        dto.setRole("USER");

        assertEquals(10L, dto.getId());
        assertEquals("Reader", dto.getName());
        assertEquals("reader@example.com", dto.getEmail());
        assertEquals("plain-password", dto.getPassword());
        assertEquals("USER", dto.getRole());
    }

    @Test
    void userEntityConstructorsAndAccessorsWork() {
        User user = new User(1L, "Reader", "encoded-password", "USER");
        user.setEmail("reader@example.com");

        assertEquals(1L, user.getId());
        assertEquals("Reader", user.getUsername());
        assertEquals("reader@example.com", user.getEmail());
        assertEquals("encoded-password", user.getPassword());
        assertEquals("USER", user.getRole());

        user.setId(2L);
        user.setUsername("Updated Reader");
        user.setPassword("new-hash");
        user.setRole("ADMIN");

        assertEquals(2L, user.getId());
        assertEquals("Updated Reader", user.getUsername());
        assertEquals("new-hash", user.getPassword());
        assertEquals("ADMIN", user.getRole());
    }
}
