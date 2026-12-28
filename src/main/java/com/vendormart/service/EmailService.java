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
