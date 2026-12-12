
package com.pms.backend.service.impl;

import com.pms.backend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sendFrom;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private void sendEmail(String email, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sendFrom);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    // OTP EMAIL
    @Override
    public void sendOtp(String email, String otp) {
        sendEmail(
                email,
                "OTP Verification - Placement Management System",
                "Your OTP is: " + otp +
                        "\n\nThis OTP is valid for 5 minutes." +
                        "\n\nDo not share it with anyone."
        );
    }

    // NEW DRIVE EMAIL
    @Override
    public void sendNewDriveEmail(
            String email,
            String companyName,
            String role,
            String jobPackage,
            String jobLocation,
            LocalDateTime deadline
    ) {
        String formattedDeadline = deadline != null
                ? deadline.format(DATE_FORMATTER)
                : "Not specified";

        String formattedLocation =
                jobLocation != null && !jobLocation.isBlank()
                        ? jobLocation : "Not specified";

        String formattedPackage =
                jobPackage != null && !jobPackage.isBlank()
                        ? jobPackage : "Not specified";

        sendEmail(
                email,
                "New Placement Opportunity - " + companyName,
                "Hello Student,\n\n" +
                        "A new placement opportunity is available on PlacementHub!\n\n" +
                        "Company: " + companyName + "\n" +
                        "Role: " + role + "\n" +
                        "Package: " + formattedPackage + "\n" +
                        "Location: " + formattedLocation + "\n" +
                        "Application Deadline: " + formattedDeadline + "\n\n" +
                        "You meet the basic eligibility criteria for this drive.\n\n" +
                        "Log in to PlacementHub to view the complete details " +
                        "and apply before the deadline.\n\n" +
                        "Best wishes,\nPlacementHub Team"
        );
    }

    // SHORTLISTED EMAIL
    @Override
    public void sendShortlistedEmail(
            String email,
            String studentName,
            String companyName,
            String role
    ) {
        sendEmail(
                email,
                "Congratulations! You have been Shortlisted - " + companyName,
                "Hello " + studentName + ",\n\n" +
                        "Congratulations!\n\n" +
                        "You have been shortlisted for the next stage of the " +
                        "placement selection process.\n\n" +
                        "Company: " + companyName + "\n" +
                        "Role: " + role + "\n\n" +
                        "Please log in to PlacementHub to check further updates.\n\n" +
                        "All the best for your next round!\n\n" +
                        "Best wishes,\nPlacementHub Team"
        );
    }

    // REJECTED EMAIL
    @Override
    public void sendRejectedEmail(
            String email,
            String studentName,
            String companyName,
            String role
    ) {
        sendEmail(
                email,
                "Application Update - " + companyName,
                "Hello " + studentName + ",\n\n" +
                        "Thank you for your interest in this opportunity.\n\n" +
                        "Unfortunately, your application has not been selected " +
                        "for the next stage.\n\n" +
                        "Company: " + companyName + "\n" +
                        "Role: " + role + "\n\n" +
                        "We encourage you to apply for future opportunities " +
                        "on PlacementHub.\n\n" +
                        "Best wishes,\nPlacementHub Team"
        );
    }

    // INTERVIEW EMAIL
    @Override
    public void sendInterviewEmail(
            String email,
            String studentName,
            String companyName,
            String role,
            LocalDateTime interviewDate
    ) {
        String formattedDate = interviewDate != null
                ? interviewDate.format(DATE_FORMATTER)
                : "To be announced";

        sendEmail(
                email,
                "Interview Scheduled - " + companyName,
                "Hello " + studentName + ",\n\n" +
                        "Congratulations! Your interview has been scheduled.\n\n" +
                        "Company: " + companyName + "\n" +
                        "Role: " + role + "\n" +
                        "Interview Date: " + formattedDate + "\n\n" +
                        "Please log in to PlacementHub for further details.\n\n" +
                        "Best wishes,\nPlacementHub Team"
        );
    }

    // OFFER LETTER EMAIL
    @Override
    public void sendOfferLetterEmail(
            String email,
            String studentName,
            String companyName,
            String role
    ) {
        sendEmail(
                email,
                "Congratulations! Job Offer - " + companyName,
                "Hello " + studentName + ",\n\n" +
                        "Congratulations on your selection!\n\n" +
                        "You have received a job offer from " + companyName + ".\n\n" +
                        "Company: " + companyName + "\n" +
                        "Role: " + role + "\n\n" +
                        "Please log in to PlacementHub to view your offer details.\n\n" +
                        "We wish you success in your career!\n\n" +
                        "Best wishes,\nPlacementHub Team"
        );
    }
}
