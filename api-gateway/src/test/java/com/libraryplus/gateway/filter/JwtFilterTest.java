package com.libraryplus.gateway.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

class JwtFilterTest {

    private static final String JWT_SECRET = "myverystrongsecretkeymyverystrongsecretkey123";
    private static final String DEFAULT_ADMIN_EMAIL = "prathampartha21@gmail.com";

    private JwtFilter jwtFilter;

    @BeforeEach
    void setUp() {
        jwtFilter = new JwtFilter();
        ReflectionTestUtils.setField(jwtFilter, "secret", JWT_SECRET);
    }

    @Test
    void allowsDefaultAdminToCreateBooks() {
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = exchange -> {
            chainCalled.set(true);
            return Mono.empty();
        };

        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.POST, "/books")
                .header("Authorization", "Bearer " + createToken(DEFAULT_ADMIN_EMAIL, "ADMIN"))
                .build();

        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtFilter.filter(exchange, chain).block();

        assertTrue(chainCalled.get());
        assertEquals(null, exchange.getResponse().getStatusCode());
    }

    @Test
    void blocksOtherAdminFromCreatingBooks() {
        GatewayFilterChain chain = exchange -> Mono.empty();
        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.POST, "/books")
                .header("Authorization", "Bearer " + createToken("admin@example.com", "ADMIN"))
                .build();

        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtFilter.filter(exchange, chain).block();

        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
    }

    @Test
    void blocksUserFromCreatingBooks() {
        GatewayFilterChain chain = exchange -> Mono.empty();
        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.POST, "/books")
                .header("Authorization", "Bearer " + createToken("USER"))
                .build();

        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtFilter.filter(exchange, chain).block();

        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
    }

    @Test
    void blocksUserFromDeletingBooks() {
        GatewayFilterChain chain = exchange -> Mono.empty();
        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.DELETE, "/books")
                .header("Authorization", "Bearer " + createToken("USER"))
                .build();

        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtFilter.filter(exchange, chain).block();

        assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode());
    }

    @Test
    void allowsPasswordResetWithoutToken() {
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = exchange -> {
            chainCalled.set(true);
            return Mono.empty();
        };

        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.POST, "/auth/password-reset/request")
                .build();

        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtFilter.filter(exchange, chain).block();

        assertTrue(chainCalled.get());
        assertEquals(null, exchange.getResponse().getStatusCode());
    }

    @Test
    void rejectsTokenSignedWithDifferentSecret() {
        GatewayFilterChain chain = exchange -> Mono.empty();
        MockServerHttpRequest request = MockServerHttpRequest
                .method(HttpMethod.GET, "/users")
                .header("Authorization", "Bearer " + createTokenWithSecret("ADMIN", "differentsecretdifferentsecret123"))
                .build();

        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        jwtFilter.filter(exchange, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    private String createToken(String role) {
        return createToken("user@example.com", role);
    }

    private String createToken(String email, String role) {
        return createTokenWithSecret(email, role, JWT_SECRET);
    }

    private String createTokenWithSecret(String role, String secret) {
        return createTokenWithSecret("user@example.com", role, secret);
    }

    private String createTokenWithSecret(String email, String role, String secret) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .setSubject(email)
                .claim("name", "Test User")
                .claim("role", role)
                .signWith(key)
                .compact();
    }
}
