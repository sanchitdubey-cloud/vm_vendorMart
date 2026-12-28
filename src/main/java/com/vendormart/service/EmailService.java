package com.vendormart.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Optional SMTP email notification service.
 * Activates automatically when SMTP_HOST is configured in .env / Railway variables;
 * safely logs as a no-op when unconfigured so the app runs 100% free without SMTP credentials.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String smtpHost;
    private final String fromAddress;

    public EmailService(@Autowired(required = false) JavaMailSender mailSender,
                        @Value("${spring.mail.host:}") String smtpHost,
                        @Value("${app.mail.from:no-reply@melamitra.in}") String fromAddress) {
        this.mailSender = mailSender;
        this.smtpHost = smtpHost == null ? "" : smtpHost.trim();
        this.fromAddress = fromAddress;
    }

    public boolean isConfigured() {
        return mailSender != null && !smtpHost.isEmpty();
    }

    public boolean sendPlainEmail(String to, String subject, String body) {
        if (!isConfigured()) {
            log.info("[EmailService NO-OP] SMTP not configured. Would send '{}' to {}", subject, to);
            return false;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            log.info("Email sent: '{}' -> {}", subject, to);
            return true;
        } catch (Exception ex) {
            log.warn("Failed to send email '{}' to {}: {}", subject, to, ex.getMessage());
            return false;
        }
    }

    public boolean sendWelcomeEmail(String to, String fullName, String roleName, String userCode) {
        String subject = "Welcome to MelaMitra — " + roleName + " Account Ready";
        String body = "Namaste " + fullName + ",\n\n"
                + "Welcome to MelaMitra (Explore • Support • Celebrate)!\n"
                + "Your " + roleName + " account (" + userCode + ") is now active.\n\n"
                + "Thank you for supporting Make in India and small businesses across Bharat.\n\n"
                + "Warm regards,\nTeam MelaMitra";
        return sendPlainEmail(to, subject, body);
    }

    public boolean sendPasswordResetEmail(String to, String resetUrl) {
        String subject = "MelaMitra — Password Reset Request";
        String body = "Namaste,\n\n"
                + "We received a request to reset your MelaMitra account password.\n"
                + "Use the link below (valid for 30 minutes):\n\n"
                + resetUrl + "\n\n"
                + "If you did not request this, you can safely ignore this email.\n\n"
                + "Warm regards,\nTeam MelaMitra";
        return sendPlainEmail(to, subject, body);
    }
}
