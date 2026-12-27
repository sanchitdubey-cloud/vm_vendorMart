package com.vendormart.service;

import com.vendormart.config.SecurityConfig;
import com.vendormart.util.TokenHashUtil;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHashingTest {

    private final PasswordEncoder encoder = new SecurityConfig().passwordEncoder();

    @Test
    void encodesPasswordWithSaltedBcryptStrength12() {
        String raw = "Bharat@2026!";
        String hash1 = encoder.encode(raw);
        String hash2 = encoder.encode(raw);

        assertNotEquals(raw, hash1, "Raw password must never be stored directly");
        assertNotEquals(hash1, hash2, "Salted BCrypt hashes for identical passwords must differ");
        assertTrue(hash1.startsWith("$2a$12$") || hash1.startsWith("$2b$12$"),
                "BCrypt strength must be 12");
        assertTrue(encoder.matches(raw, hash1));
        assertTrue(encoder.matches(raw, hash2));
        assertFalse(encoder.matches("WrongPassword", hash1));
    }

    @Test
    void hashesResetTokensDeterministicallyWithSha256() {
        String rawToken = "abc123resetTokenSample";
        String hash1 = TokenHashUtil.sha256Hex(rawToken);
        String hash2 = TokenHashUtil.sha256Hex(rawToken);

        assertNotEquals(rawToken, hash1);
        assertEquals(hash1, hash2);
        assertEquals(64, hash1.length(), "SHA-256 hex digest must be 64 characters");
    }
}
