
package com.pms.backend.service.impl;

import com.pms.backend.dto.request.NotificationRequest;
import com.pms.backend.dto.response.ApplicationResponse;

import com.pms.backend.entity.Application;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.entity.Student;
import com.pms.backend.entity.User;

import com.pms.backend.enums.ApplicationStatus;
import com.pms.backend.enums.AuditAction;

import com.pms.backend.repository.ApplicationRepository;
import com.pms.backend.repository.PlacementDriveRepository;
import com.pms.backend.repository.StudentRepository;

import com.pms.backend.service.ApplicationService;
import com.pms.backend.service.EmailService;
import com.pms.backend.service.NotificationService;
import com.pms.backend.service.AuditLogService;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private static final Logger log =
            LoggerFactory.getLogger(ApplicationServiceImpl.class);

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final PlacementDriveRepository placementDriveRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final AuditLogService auditLogService;

    // CONVERT APPLICATION TO RESPONSE
    private ApplicationResponse toResponse(Application app) {

        PlacementDrive drive = app.getDrive();
        Student student = app.getStudent();

        return ApplicationResponse.builder()
                .id(app.getId())
                .studentId(student.getId())
                .studentName(
                        student.getUser().getFirstName() + " " +
                                student.getUser().getLastName()
                )
                .rollNumber(student.getRollNumber())
                .driveId(drive.getId())
                .companyName(drive.getCompany().getName())
                .role(drive.getRole())
                .jobPackage(drive.getJobPackage())
                .jobLocation(drive.getJobLocation())
                .status(app.getStatus())
                .appliedAt(app.getAppliedAt())
                .build();
    }

    // APPLY FOR DRIVE
    @Override
    @Transactional
    public ApplicationResponse applyForDrive(
            Long studentId,
            Long driveId
    ) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        PlacementDrive drive = placementDriveRepository.findById(driveId)
                .orElseThrow(() ->
                        new RuntimeException("Placement Drive not found"));

        if (applicationRepository.existsByStudentAndDrive(student, drive)) {
            throw new RuntimeException(
                    "You have already applied for this drive."
            );
        }

        // Branch eligibility
        if (drive.getEligibleBranches() != null &&
                !drive.getEligibleBranches().isEmpty() &&
                !drive.getEligibleBranches().contains(student.getBranch())) {

            throw new RuntimeException(
                    "Not eligible: Your branch is " +
                            student.getBranch() +
                            ", but this drive accepts: " +
                            drive.getEligibleBranches()
                                    .stream()
                                    .map(String::valueOf)
                                    .collect(Collectors.joining(", "))
            );
        }

        // CGPA eligibility
        if (drive.getMinCgpa() != null &&
                student.getCgpa() < drive.getMinCgpa()) {

            throw new RuntimeException(
                    "Not eligible: Minimum CGPA required is " +
                            drive.getMinCgpa() +
                            ", but your CGPA is " +
                            student.getCgpa()
            );
        }

        // Backlog eligibility
        if (drive.getBacklogRestrictions() != null &&
                student.getBacklogs() > drive.getBacklogRestrictions()) {

            throw new RuntimeException(
                    "Not eligible: Maximum allowed backlogs are " +
                            drive.getBacklogRestrictions() +
                            ", but you have " +
                            student.getBacklogs()
            );
        }

        // Graduation year eligibility
        if (drive.getGraduationYear() != null &&
                !drive.getGraduationYear()
                        .equals(student.getGraduationYear())) {

            throw new RuntimeException(
                    "Not eligible: Required graduation year is " +
                            drive.getGraduationYear() +
                            ", but your graduation year is " +
                            student.getGraduationYear()
            );
        }

        // Deadline eligibility
        if (drive.getDeadline() != null &&
                drive.getDeadline().isBefore(LocalDateTime.now())) {

            throw new RuntimeException(
                    "Application closed: The deadline for this drive was " +
                            drive.getDeadline()
            );
        }

        Application application = Application.builder()
                .student(student)
                .drive(drive)
                .status(ApplicationStatus.APPLIED)
                .build();

        Application savedApplication =
                applicationRepository.save(application);

        // MODULE 17: AUDIT LOG
        auditLogService.log(
                AuditAction.APPLICATION_SUBMITTED,
                "Student applied for drive: " + driveId
        );

        // Notification: Application Submitted
        NotificationRequest notificationRequest =
                NotificationRequest.builder()
                        .userId(student.getUser().getId())
                        .title("Application Submitted")
                        .message(
                                "Your application for " +
                                        drive.getCompany().getName() +
                                        " has been submitted successfully."
                        )
                        .build();

        notificationService.createNotification(notificationRequest);

        return toResponse(savedApplication);
    }

    // WITHDRAW APPLICATION
    @Override
    public void withdrawApplication(Long applicationId) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Application not found"));

        checkStudentOwnership(application);

        application.setStatus(ApplicationStatus.WITHDRAWN);

        applicationRepository.save(application);

        Student student = application.getStudent();
        PlacementDrive drive = application.getDrive();

        NotificationRequest notificationRequest =
                NotificationRequest.builder()
                        .userId(student.getUser().getId())
                        .title("Application Withdrawn")
                        .message(
                                "Your application for " +
                                        drive.getCompany().getName() +
                                        " has been withdrawn successfully."
                        )
                        .build();

        notificationService.createNotification(notificationRequest);
    }

    // GET APPLICATIONS BY STUDENT
    @Override
    public List<ApplicationResponse> getApplicationsByStudent(
            Long studentId
    ) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        checkStudentOwnership(student);

        return applicationRepository.findByStudent(student)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // GET APPLICATIONS BY DRIVE
    @Override
    public List<ApplicationResponse> getApplicationsByDrive(
            Long driveId
    ) {

        PlacementDrive drive = placementDriveRepository.findById(driveId)
                .orElseThrow(() ->
                        new RuntimeException("Placement Drive not found"));

        return applicationRepository.findByDrive(drive)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // UPDATE APPLICATION STATUS + EMAIL NOTIFICATIONS
    @Override
    public ApplicationResponse updateApplicationStatus(
            Long applicationId,
            ApplicationStatus status
    ) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Application not found"));

        ApplicationStatus previousStatus = application.getStatus();

        application.setStatus(status);

        Application updatedApplication =
                applicationRepository.save(application);

        Student student = application.getStudent();
        PlacementDrive drive = application.getDrive();

        String studentName =
                student.getUser().getFirstName() + " " +
                        student.getUser().getLastName();

        String email = student.getUser().getEmail();
        String companyName = drive.getCompany().getName();
        String role = drive.getRole();

        NotificationRequest notificationRequest =
                NotificationRequest.builder()
                        .userId(student.getUser().getId())
                        .title("Application Status Updated")
                        .message(
                                "Your application for " +
                                        companyName +
                                        " has been updated to " +
                                        status + "."
                        )
                        .build();

        notificationService.createNotification(notificationRequest);

        if (previousStatus != status) {

            try {

                switch (status) {

                    case SHORTLISTED:
                        emailService.sendShortlistedEmail(
                                email, studentName, companyName, role
                        );
                        break;

                    case REJECTED:
                        emailService.sendRejectedEmail(
                                email, studentName, companyName, role
                        );
                        break;

                    case INTERVIEW:
                        emailService.sendInterviewEmail(
                                email, studentName, companyName, role, null
                        );
                        break;

                    case OFFERED:
                        emailService.sendOfferLetterEmail(
                                email, studentName, companyName, role
                        );
                        break;

                    default:
                        break;
                }

                log.info(
                        "Status email processed for {}: {}",
                        email,
                        status
                );

            } catch (Exception e) {

                log.error(
                        "Failed to send status email for application {}",
                        applicationId,
                        e
                );
            }
        }

        return toResponse(updatedApplication);
    }

    // AUTHORIZATION HELPERS
    private void checkStudentOwnership(Student student) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                authentication.getPrincipal() == null) {

            throw new AccessDeniedException("Authentication required");
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return;
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof User)) {
            throw new AccessDeniedException("Access denied");
        }

        User loggedInUser = (User) principal;

        if (!student.getUser().getId().equals(loggedInUser.getId())) {
            throw new AccessDeniedException(
                    "You can only access your own applications");
        }
    }

    private void checkStudentOwnership(Application application) {

        checkStudentOwnership(application.getStudent());
    }
}
