package com.vendormart.repository;

import com.vendormart.model.PasswordResetToken;
import com.vendormart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);
    Optional<PasswordResetToken> findFirstByUserAndOtpHashAndUsedFalse(User user, String otpHash);
    List<PasswordResetToken> findByUserAndUsedFalse(User user);
}
