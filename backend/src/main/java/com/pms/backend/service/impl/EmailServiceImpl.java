package com.pms.backend.service.impl;

import com.pms.backend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sendFrom;

    // EMAIL PROVIDER CONFIGURATION

    @Value("${app.email.provider:smtp}")
    private String emailProvider = "smtp";

    @Value("${brevo.api.key:}")
    private String brevoApiKey;

    @Value("${brevo.sender.email:}")
    private String brevoSenderEmail;

    @Value("${brevo.sender.name:SKYPMS-PlacementHub}")
    private String brevoSenderName;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    // BREVO REST CLIENT

    private final RestClient restClient = createRestClient();

    private static RestClient createRestClient() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(10000);
        factory.setReadTimeout(15000);

        return RestClient.builder()
                .baseUrl("https://api.brevo.com/v3")
                .requestFactory(factory)
                .build();
    }

    // COMMON EMAIL DELIVERY METHOD

    private void sendEmail(String email, String subject, String body) {

        if ("brevo".equalsIgnoreCase(emailProvider)) {
            sendViaBrevo(email, subject, body);
            return;
        }

        if ("smtp".equalsIgnoreCase(emailProvider)) {
            sendViaSmtp(email, subject, body);
            return;
        }

        throw new IllegalStateException("Unsupported email provider");
    }

    // SMTP EMAIL DELIVERY - LOCAL DEVELOPMENT

    private void sendViaSmtp(String email, String subject, String body) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sendFrom);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    // BREVO EMAIL DELIVERY - CLOUD PRODUCTION

    private void sendViaBrevo(String email, String subject, String body) {

        if (brevoApiKey == null || brevoApiKey.isBlank()) {
            throw new IllegalStateException("Brevo API key is not configured");
        }

        if (brevoSenderEmail == null || brevoSenderEmail.isBlank()) {
            throw new IllegalStateException("Brevo sender email is not configured");
        }

        Map<String, Object> request = Map.of(
                "sender", Map.of(
                        "name", brevoSenderName,
                        "email", brevoSenderEmail
                ),
                "to", List.of(
                        Map.of("email", email)
                ),
                "subject", subject,
                "textContent", body
        );

        try {

            restClient.post()
                    .uri("/smtp/email")
                    .header("api-key", brevoApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException exception) {

            throw new IllegalStateException(
                    "Email delivery failed through Brevo",
                    exception
            );
        }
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
