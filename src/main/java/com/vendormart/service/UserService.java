package com.vendormart.service;

import com.vendormart.dto.SignupRequest;
import com.vendormart.model.PasswordResetToken;
import com.vendormart.model.Role;
import com.vendormart.model.User;
import com.vendormart.repository.PasswordResetTokenRepository;
import com.vendormart.repository.UserRepository;
import com.vendormart.util.TokenHashUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordResetTokenRepository tokenRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(SignupRequest req) {
        String cleanEmail = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and Confirm Password do not match.");
        }

        // Role-specific required checks
        if (req.getRole() == Role.ORGANIZER && isBlank(req.getOrganizationName())) {
            throw new IllegalArgumentException("Organization / Committee Name is required for Organizers.");
        }
        if (req.getRole() == Role.VENDOR && isBlank(req.getBusinessName())) {
            throw new IllegalArgumentException("Business / Stall Brand Name is required for Vendors.");
        }

        User user = new User();
        user.setRole(req.getRole());
        user.setUniqueUserCode(generateUserCode(req.getRole()));
        user.setFullName(req.getFullName().trim());
        user.setEmail(cleanEmail);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setPhone(req.getPhone().trim());
        user.setDateOfBirth(req.getDateOfBirth());
        user.setGender(trimOrNull(req.getGender()));
        user.setAddressLine(req.getAddressLine().trim());
        user.setCity(req.getCity().trim());
        user.setState(req.getState().trim());
        user.setPincode(req.getPincode().trim());
        user.setBio(trimOrNull(req.getBio()));
        user.setMakeInIndiaPledge(req.isMakeInIndiaPledge());

        if (req.getRole() == Role.ORGANIZER) {
            user.setOrganizationName(trimOrNull(req.getOrganizationName()));
            user.setOrganizationType(resolveOther(req.getOrganizationType(), req.getOtherOrganizationType()));
            user.setOrganizerLicense(trimOrNull(req.getOrganizerLicense()));
            user.setGstOrUdyamNumber(trimOrNull(req.getGstOrUdyamNumber()));
            user.setWebsiteUrl(trimOrNull(req.getWebsiteUrl()));
        } else if (req.getRole() == Role.VENDOR) {
            user.setBusinessName(trimOrNull(req.getBusinessName()));
            user.setBusinessCategory(resolveOther(req.getBusinessCategory(), req.getOtherBusinessCategory()));
            user.setCraftOriginState(trimOrNull(req.getCraftOriginState()));
            user.setYearsInBusiness(req.getYearsInBusiness());
            user.setProductDescription(trimOrNull(req.getProductDescription()));
            user.setGstOrUdyamNumber(trimOrNull(req.getGstOrUdyamNumber()));
            user.setWebsiteUrl(trimOrNull(req.getWebsiteUrl()));
        } else {
            user.setInterests(trimOrNull(req.getInterests()));
            user.setIdProofType(resolveOther(req.getIdProofType(), req.getOtherIdProofType()));
            user.setIdProofLast4(trimOrNull(req.getIdProofLast4()));
        }

        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    public record ResetChallenge(String rawToken, String rawOtp) {}

    @Transactional
    public String createPasswordResetToken(String email) {
        return createPasswordResetChallenge(email).rawToken();
    }

    @Transactional
    public ResetChallenge createPasswordResetChallenge(String email) {
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("No account found with that email address."));

        // Invalidate previous unused tokens/OTPs
        List<PasswordResetToken> existing = tokenRepository.findByUserAndUsedFalse(user);
        for (PasswordResetToken t : existing) {
            t.setUsed(true);
        }
        tokenRepository.saveAll(existing);

        String rawToken = UUID.randomUUID().toString().replace("-", "");
        String rawOtp = String.format("%06d", RANDOM.nextInt(1_000_000));
        String tokenHash = TokenHashUtil.sha256Hex(rawToken);
        String otpHash = TokenHashUtil.sha256Hex(rawOtp);
        PasswordResetToken resetToken = new PasswordResetToken(
                tokenHash, otpHash, user, LocalDateTime.now().plusMinutes(30));
        tokenRepository.save(resetToken);

        log.info("Password reset token + OTP generated for {} (expires in 30 mins)", user.getEmail());
        return new ResetChallenge(rawToken, rawOtp);
    }

    @Transactional
    public void resetPasswordWithOtp(String email, String otp, String newPassword, String confirmPassword) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email address is required.");
        }
        if (otp == null || !otp.trim().matches("^\\d{6}$")) {
            throw new IllegalArgumentException("Please enter a valid 6-digit OTP.");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        User user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or OTP."));
        String otpHash = TokenHashUtil.sha256Hex(otp.trim());
        PasswordResetToken resetToken = tokenRepository.findFirstByUserAndOtpHashAndUsedFalse(user, otpHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or already used OTP."));
        if (resetToken.isExpired()) {
            throw new IllegalArgumentException("This OTP has expired. Please request a new one.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    public PasswordResetToken validateResetToken(String rawToken) {
        String tokenHash = TokenHashUtil.sha256Hex(rawToken);
        PasswordResetToken resetToken = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset link."));
        if (resetToken.isUsed()) {
            throw new IllegalArgumentException("This reset link has already been used.");
        }
        if (resetToken.isExpired()) {
            throw new IllegalArgumentException("This reset link has expired. Please request a new one.");
        }
        return resetToken;
    }

    @Transactional
    public void resetPassword(String token, String newPassword, String confirmPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        PasswordResetToken resetToken = validateResetToken(token);
        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    @Transactional
    public User updateProfile(User user, String fullName, String phone, String addressLine,
                              String city, String state, String pincode, String bio,
                              String orgOrBizName, String categoryOrType, String gstOrUdyam,
                              String websiteUrl, String productDescription, String interests) {
        user.setFullName(fullName.trim());
        user.setPhone(phone.trim());
        user.setAddressLine(addressLine.trim());
        user.setCity(city.trim());
        user.setState(state.trim());
        user.setPincode(pincode.trim());
        user.setBio(trimOrNull(bio));

        if (user.getRole() == Role.ORGANIZER) {
            if (!isBlank(orgOrBizName)) user.setOrganizationName(orgOrBizName.trim());
            user.setOrganizationType(trimOrNull(categoryOrType));
            user.setGstOrUdyamNumber(trimOrNull(gstOrUdyam));
            user.setWebsiteUrl(trimOrNull(websiteUrl));
        } else if (user.getRole() == Role.VENDOR) {
            if (!isBlank(orgOrBizName)) user.setBusinessName(orgOrBizName.trim());
            user.setBusinessCategory(trimOrNull(categoryOrType));
            user.setGstOrUdyamNumber(trimOrNull(gstOrUdyam));
            user.setWebsiteUrl(trimOrNull(websiteUrl));
            user.setProductDescription(trimOrNull(productDescription));
        } else {
            user.setInterests(trimOrNull(interests));
        }
        return userRepository.save(user);
    }

    private String generateUserCode(Role role) {
        String prefix = switch (role) {
            case ADMIN -> "ADM";
            case ORGANIZER -> "ORG";
            case VENDOR -> "VND";
            case CUSTOMER -> "CUS";
        };
        int num = 10000 + RANDOM.nextInt(89999);
        return "VM-" + prefix + "-" + num;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String resolveOther(String selected, String customValue) {
        if ("Other".equalsIgnoreCase(selected != null ? selected.trim() : "") && !isBlank(customValue)) {
            return customValue.trim();
        }
        return trimOrNull(selected);
    }

    private String trimOrNull(String s) {
        return isBlank(s) ? null : s.trim();
    }
}
