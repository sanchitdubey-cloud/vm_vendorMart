package com.vendormart.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Dual-transport email notification service:
 * 1) Brevo HTTPS API (port 443) when BREVO_API_KEY is set — recommended for Railway/cloud hosts
 *    that block outbound SMTP ports (25/465/587).
 * 2) Standard SMTP (port 587) when SMTP_HOST is set — ideal for local development.
 * 3) Graceful no-op when neither is configured.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final JavaMailSender mailSender;
    private final String smtpHost;
    private final String brevoApiKey;
    private final String fromAddress;
    private final HttpClient httpClient;

    public EmailService(@Autowired(required = false) JavaMailSender mailSender,
                        @Value("${spring.mail.host:}") String smtpHost,
                        @Value("${app.mail.from:no-reply@melamitra.in}") String fromAddress) {
        this(mailSender, smtpHost, fromAddress, "");
    }

    @Autowired
    public EmailService(@Autowired(required = false) JavaMailSender mailSender,
                        @Value("${spring.mail.host:}") String smtpHost,
                        @Value("${app.mail.from:no-reply@melamitra.in}") String fromAddress,
                        @Value("${app.mail.brevo-api-key:}") String brevoApiKey) {
        this.mailSender = mailSender;
        this.smtpHost = smtpHost == null ? "" : smtpHost.trim();
        this.fromAddress = fromAddress == null || fromAddress.isBlank() ? "no-reply@melamitra.in" : fromAddress.trim();
        this.brevoApiKey = brevoApiKey == null ? "" : brevoApiKey.trim();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public boolean isBrevoApiConfigured() {
        return !brevoApiKey.isEmpty();
    }

    public boolean isSmtpConfigured() {
        return mailSender != null && !smtpHost.isEmpty();
    }

    public boolean isConfigured() {
        return isBrevoApiConfigured() || isSmtpConfigured();
    }

    public boolean sendPlainEmail(String to, String subject, String body) {
        if (!isConfigured()) {
            log.info("[EmailService NO-OP] Neither BREVO_API_KEY nor SMTP_HOST configured. Would send '{}' to {}", subject, to);
            return false;
        }
        // Prefer Brevo HTTPS API (port 443) — works on Railway where outbound SMTP ports are blocked
        if (isBrevoApiConfigured()) {
            return sendViaBrevoApi(to, subject, body);
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            log.info("Email sent via SMTP: '{}' -> {}", subject, to);
            return true;
        } catch (Exception ex) {
            log.warn("Failed to send email via SMTP '{}' to {}: {}", subject, to, ex.getMessage());
            return false;
        }
    }

    private boolean sendViaBrevoApi(String to, String subject, String body) {
        try {
            Map<String, Object> payload = Map.of(
                    "sender", Map.of("name", "MelaMitra", "email", fromAddress),
                    "to", List.of(Map.of("email", to)),
                    "subject", subject,
                    "textContent", body
            );
            String json = OBJECT_MAPPER.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BREVO_API_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("accept", "application/json")
                    .header("content-type", "application/json")
                    .header("api-key", brevoApiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                log.info("Email sent via Brevo HTTPS API: '{}' -> {} (status={})", subject, to, response.statusCode());
                return true;
            }
            log.warn("Brevo HTTPS API error sending '{}' to {}: status={} body={}",
                    subject, to, response.statusCode(), response.body());
            return false;
        } catch (Exception ex) {
            log.warn("Failed to send email via Brevo HTTPS API '{}' to {}: {}", subject, to, ex.getMessage());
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
        return sendPasswordResetEmail(to, resetUrl, null);
    }

    public boolean sendPasswordResetEmail(String to, String resetUrl, String otp) {
        String subject = "MelaMitra — Password Reset OTP & Link";
        String otpSection = (otp != null && !otp.isBlank())
                ? "Option 1 — Enter this 6-digit OTP on the Forgot Password page:\n\n    " + otp + "\n\n"
                  + "Option 2 — Or click the direct reset link below:\n\n"
                : "Use the link below:\n\n";
        String body = "Namaste,\n\n"
                + "We received a request to reset your MelaMitra account password (valid for 30 minutes).\n\n"
                + otpSection
                + resetUrl + "\n\n"
                + "Using either the OTP or the link will automatically invalidate the other.\n"
                + "If you did not request this, you can safely ignore this email.\n\n"
                + "Warm regards,\nTeam MelaMitra";
        return sendPlainEmail(to, subject, body);
    }

    public boolean sendEventCreatedEmail(String organizerEmail, String organizerName,
                                         String eventCode, String eventTitle, String city, String dates) {
        String subject = "MelaMitra — Your Festival '" + eventTitle + "' Is Live!";
        String body = "Namaste " + organizerName + ",\n\n"
                + "Congratulations! Your brand festival has been published on MelaMitra.\n\n"
                + "Event Code: " + eventCode + "\n"
                + "Festival:   " + eventTitle + "\n"
                + "Location:   " + city + "\n"
                + "Dates:      " + dates + "\n\n"
                + "Log in to your Organizer Hub to track stall bookings and QR passes in real time.\n\n"
                + "Warm regards,\nTeam MelaMitra";
        return sendPlainEmail(organizerEmail, subject, body);
    }

    public boolean sendVendorStallConfirmationEmail(String vendorEmail, String vendorName,
                                                    String eventTitle, String stallName,
                                                    String stallNumber, String regCode,
                                                    String stallSize, String feeAmount) {
        String subject = "MelaMitra — Stall Confirmed (" + stallNumber + ") for " + eventTitle;
        String body = "Namaste " + vendorName + ",\n\n"
                + "Your vendor stall booking is CONFIRMED!\n\n"
                + "Registration Code: " + regCode + "\n"
                + "Festival:          " + eventTitle + "\n"
                + "Stall Name:        " + stallName + "\n"
                + "Assigned Slot:     " + stallNumber + " (" + stallSize + ")\n"
                + "Total Fee:         ₹" + feeAmount + "\n\n"
                + "Thank you for showcasing Make in India on MelaMitra.\n\n"
                + "Warm regards,\nTeam MelaMitra";
        return sendPlainEmail(vendorEmail, subject, body);
    }

    public boolean sendOrganizerStallAlertEmail(String organizerEmail, String organizerName,
                                                String eventTitle, String vendorName,
                                                String stallName, String stallNumber, String regCode) {
        String subject = "MelaMitra — New Stall Booking (" + stallNumber + ") for " + eventTitle;
        String body = "Namaste " + organizerName + ",\n\n"
                + "A new vendor has booked a stall for your festival '" + eventTitle + "'.\n\n"
                + "Registration Code: " + regCode + "\n"
                + "Vendor:            " + vendorName + "\n"
                + "Stall Name:        " + stallName + "\n"
                + "Assigned Slot:     " + stallNumber + "\n\n"
                + "View all registrations in your Organizer Hub.\n\n"
                + "Warm regards,\nTeam MelaMitra";
        return sendPlainEmail(organizerEmail, subject, body);
    }

    public boolean sendCustomerPassConfirmationEmail(String to, String holderName,
                                                     String eventTitle, String passId,
                                                     String passType, String entryGate,
                                                     String dates, String venue,
                                                     String amountPaid, String passUrl) {
        String subject = "MelaMitra — Your QR Festival Pass (" + passId + ") for " + eventTitle;
        String body = "Namaste " + holderName + ",\n\n"
                + "Your official MelaMitra QR Festival ID Pass is ready!\n\n"
                + "Unique Pass ID: " + passId + "\n"
                + "Festival:       " + eventTitle + "\n"
                + "Pass Tier:      " + passType + "\n"
                + "Entry Gate:     " + entryGate + "\n"
                + "Dates:          " + dates + "\n"
                + "Venue:          " + venue + "\n"
                + "Amount Paid:    ₹" + amountPaid + "\n\n"
                + "View, print, or download your QR ID Card here:\n" + passUrl + "\n\n"
                + "Explore • Support • Celebrate!\nTeam MelaMitra";
        return sendPlainEmail(to, subject, body);
    }

    public boolean sendOrganizerPassAlertEmail(String organizerEmail, String organizerName,
                                               String eventTitle, String holderName,
                                               String passId, String passType) {
        String subject = "MelaMitra — New Pass Issued (" + passId + ") for " + eventTitle;
        String body = "Namaste " + organizerName + ",\n\n"
                + "A new visitor pass has been issued for '" + eventTitle + "'.\n\n"
                + "Unique Pass ID: " + passId + "\n"
                + "Visitor Name:   " + holderName + "\n"
                + "Pass Tier:      " + passType + "\n\n"
                + "Track live pass counts in your Organizer Hub.\n\n"
                + "Warm regards,\nTeam MelaMitra";
        return sendPlainEmail(organizerEmail, subject, body);
    }
}
