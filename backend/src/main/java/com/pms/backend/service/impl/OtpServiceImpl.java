package com.pms.backend.service.impl;

import com.pms.backend.entity.Otp;
import com.pms.backend.repository.OtpRepository;
import com.pms.backend.security.OtpRateLimiter;
import com.pms.backend.service.EmailService;
import com.pms.backend.service.OtpService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class OtpServiceImpl implements OtpService {

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private OtpRateLimiter otpRateLimiter;

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private static final int OTP_EXPIRY_MINUTES = 5;

    // GENERATE OTP

    @Override
    public synchronized void generateOtp(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        String domain = email.contains("@")
                ? email.substring(email.indexOf('@') + 1)
                .toLowerCase(Locale.ROOT)
                : "";

        if (!domain.endsWith(".edu") &&
                !domain.endsWith(".edu.in")) {
            throw new IllegalArgumentException(
                    "Only educational email addresses are allowed"
            );
        }

        // Check rate limits before generating OTP
        otpRateLimiter.checkRequest(email);

        String otp = String.valueOf(
                100000 + SECURE_RANDOM.nextInt(900000)
        );

        Otp otpEntity = otpRepository.findByEmail(email)
                .orElse(new Otp());

        otpEntity.setEmail(email);
        otpEntity.setOtp(otp);
        otpEntity.setVerified(false);
        otpEntity.setExpiryTime(
                LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES)
        );

        otpRepository.save(otpEntity);

        // Reset attempts for the newly generated OTP
        otpRateLimiter.resetAttempts(email);

        emailService.sendOtp(email, otp);
    }

    // VERIFY OTP

    @Override
    @Transactional
    public synchronized boolean verifyOtp(String email, String otp) {

        if (email == null || email.isBlank() ||
                otp == null || !otp.matches("[0-9]{6}")) {
            return false;
        }

        Otp otpEntity = otpRepository.findByEmail(email)
                .orElse(null);

        if (otpEntity == null) {
            return false;
        }

        if (otpEntity.getExpiryTime() == null ||
                !otpEntity.getExpiryTime().isAfter(LocalDateTime.now())) {
            return false;
        }

        // Limit verification attempts
        if (!otpRateLimiter.allowVerification(email)) {
            return false;
        }

        if (!otp.equals(otpEntity.getOtp())) {
            return false;
        }

        otpRepository.deleteByEmail(email);

        return true;
    }
}