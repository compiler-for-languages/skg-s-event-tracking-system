package com.skg.eventorganisers.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET =
            "unit-test-secret-key-with-more-than-thirty-two-characters-0123456789";
    private static final long ONE_HOUR_MS = 3_600_000L;

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, ONE_HOUR_MS);
    }

    @Test
    @DisplayName("Generated token exposes the subject and role claims")
    void generatedTokenContainsSubjectAndRole() {
        String token = jwtService.generateToken("customer@example.com", "CUSTOMER");

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("customer@example.com");
        assertThat(jwtService.extractRole(token)).isEqualTo("CUSTOMER");
    }

    @Test
    @DisplayName("A token signed with the configured secret is valid")
    void tokenIsValidForItsSubject() {
        String token = jwtService.generateToken("admin@example.com", "ADMIN");

        assertThat(jwtService.isTokenValid(token, "admin@example.com")).isTrue();
    }

    @Test
    @DisplayName("A token is invalid for a different subject")
    void tokenIsInvalidForDifferentSubject() {
        String token = jwtService.generateToken("admin@example.com", "ADMIN");

        assertThat(jwtService.isTokenValid(token, "other@example.com")).isFalse();
    }

    @Test
    @DisplayName("A tampered token is rejected")
    void tamperedTokenIsRejected() {
        String token = jwtService.generateToken("customer@example.com", "CUSTOMER");
        String tampered = token.substring(0, token.length() - 4) + "AAAA";

        assertThat(jwtService.isTokenValid(tampered, "customer@example.com")).isFalse();
    }

    @Test
    @DisplayName("An expired token is rejected")
    void expiredTokenIsRejected() {
        JwtService expiredService = new JwtService(SECRET, -10_000L);
        String token = expiredService.generateToken("customer@example.com", "CUSTOMER");

        assertThat(expiredService.isTokenValid(token, "customer@example.com")).isFalse();
    }

    @Test
    @DisplayName("A token signed with another key is rejected")
    void tokenSignedWithDifferentKeyIsRejected() {
        JwtService otherService = new JwtService(
                "another-secret-key-with-more-than-thirty-two-characters-9876543210", ONE_HOUR_MS);
        String token = otherService.generateToken("customer@example.com", "CUSTOMER");

        assertThat(jwtService.isTokenValid(token, "customer@example.com")).isFalse();
    }
}
