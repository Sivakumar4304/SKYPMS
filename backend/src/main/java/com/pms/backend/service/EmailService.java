
package com.pms.backend.service;

import java.time.LocalDateTime;

public interface EmailService {

    void sendOtp(String email, String otp);

    void sendNewDriveEmail(
            String email,
            String companyName,
            String role,
            String jobPackage,
            String jobLocation,
            LocalDateTime deadline
    );

    void sendShortlistedEmail(
            String email,
            String studentName,
            String companyName,
            String role
    );

    void sendRejectedEmail(
            String email,
            String studentName,
            String companyName,
            String role
    );

    void sendInterviewEmail(
            String email,
            String studentName,
            String companyName,
            String role,
            LocalDateTime interviewDate
    );

    void sendOfferLetterEmail(
            String email,
            String studentName,
            String companyName,
            String role
    );
}
