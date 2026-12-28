package com.vendormart.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailServiceTest {

    @Test
    void gracefullyNoOpsWhenSmtpHostNotConfigured() {
        EmailService service = new EmailService(null, "", "no-reply@melamitra.in");
        assertFalse(service.isConfigured());
        assertFalse(service.sendWelcomeEmail("user@example.com", "Rohan", "Customer", "VM-CUS-10001"));
        assertFalse(service.sendPasswordResetEmail("user@example.com", "https://example.com/reset"));
    }
}
