
package com.pms.backend.service.impl;

import com.pms.backend.dto.request.InterviewRequest;
import com.pms.backend.dto.request.NotificationRequest;
import com.pms.backend.dto.response.InterviewResponse;
import com.pms.backend.entity.Application;
import com.pms.backend.entity.Interview;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.entity.Student;
import com.pms.backend.entity.User;
import com.pms.backend.enums.ApplicationStatus;
import com.pms.backend.enums.InterviewMode;
import com.pms.backend.enums.InterviewStatus;
import com.pms.backend.repository.ApplicationRepository;
import com.pms.backend.repository.InterviewRepository;
import com.pms.backend.repository.PlacementDriveRepository;
import com.pms.backend.repository.StudentRepository;
import com.pms.backend.service.InterviewService;
import com.pms.backend.service.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final StudentRepository studentRepository;
    private final PlacementDriveRepository placementDriveRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationService notificationService;

    // Schedule an interview
    @Override
    @Transactional
    public InterviewResponse scheduleInterview(InterviewRequest request) {

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        PlacementDrive drive = placementDriveRepository.findById(request.getDriveId())
                .orElseThrow(() ->
                        new RuntimeException("Placement Drive not found"));

        Application application = applicationRepository
                .findByStudent(student)
                .stream()
                .filter(app -> app.getDrive().getId().equals(drive.getId()))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student has not applied for this placement drive"));

        if (interviewRepository.existsByStudentAndDrive(student, drive)) {
            throw new RuntimeException(
                    "Interview already exists for this student and drive");
        }

        if (request.getMode() == InterviewMode.ONLINE &&
                (request.getMeetingLink() == null ||
                        request.getMeetingLink().isBlank())) {
            throw new RuntimeException(
                    "Meeting link is required for online interviews");
        }

        if (request.getMode() == InterviewMode.OFFLINE) {
            request.setMeetingLink(null);
        }

        Interview interview = Interview.builder()
                .drive(drive)
                .student(student)
                .date(request.getDate())
                .mode(request.getMode())
                .meetingLink(request.getMeetingLink())
                .status(InterviewStatus.SCHEDULED)
                .build();

        Interview savedInterview = interviewRepository.save(interview);

        application.setStatus(ApplicationStatus.INTERVIEW);
        applicationRepository.save(application);

        notificationService.createNotification(
                NotificationRequest.builder()
                        .userId(student.getUser().getId())
                        .title("Interview Scheduled")
                        .message(
                                "Your interview for " +
                                        drive.getCompany().getName() + " - " +
                                        drive.getRole() +
                                        " has been scheduled on " +
                                        request.getDate() + ".")
                        .build()
        );

        return toResponse(savedInterview);
    }

    // Get interviews belonging to a student
    // Admin can view any student's interviews.
    // Student can view only their own interviews.
    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviewsByStudent(Long studentId) {

        User user = getAuthenticatedUser();

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        boolean isOwnProfile =
                student.getUser().getId().equals(user.getId());

        if (!isAdmin(user) && !isOwnProfile) {
            throw new AccessDeniedException(
                    "You can only view your own interviews");
        }

        return interviewRepository.findByStudent(student)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get interviews for a placement drive
    // Access is restricted to admins by SecurityConfig.
    @Override
    @Transactional(readOnly = true)
    public List<InterviewResponse> getInterviewsByDrive(Long driveId) {

        PlacementDrive drive = placementDriveRepository.findById(driveId)
                .orElseThrow(() ->
                        new RuntimeException("Placement Drive not found"));

        return interviewRepository.findByDrive(drive)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get a single interview
    // Admin can view any interview; student can view only their own.
    @Override
    @Transactional(readOnly = true)
    public InterviewResponse getInterviewById(Long id) {

        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found"));

        User user = getAuthenticatedUser();

        boolean isOwnInterview = interview.getStudent()
                .getUser()
                .getId()
                .equals(user.getId());

        if (!isAdmin(user) && !isOwnInterview) {
            throw new AccessDeniedException(
                    "You can only view your own interview");
        }

        return toResponse(interview);
    }

    // Reschedule or update an interview
    // Access is restricted to admins by SecurityConfig.
    @Override
    @Transactional
    public InterviewResponse updateInterview(
            Long id,
            InterviewRequest request) {

        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found"));

        if (request.getDate() != null) {
            interview.setDate(request.getDate());
        }

        if (request.getMode() != null) {
            interview.setMode(request.getMode());
        }

        if (interview.getMode() == InterviewMode.ONLINE) {

            if (request.getMeetingLink() == null ||
                    request.getMeetingLink().isBlank()) {
                throw new RuntimeException(
                        "Meeting link is required for online interviews");
            }

            interview.setMeetingLink(request.getMeetingLink());

        } else {
            interview.setMeetingLink(null);
        }

        interview.setStatus(InterviewStatus.RESCHEDULED);

        Interview updatedInterview = interviewRepository.save(interview);

        notificationService.createNotification(
                NotificationRequest.builder()
                        .userId(interview.getStudent().getUser().getId())
                        .title("Interview Rescheduled")
                        .message(
                                "Your interview for " +
                                        interview.getDrive().getCompany().getName() +
                                        " has been rescheduled to " +
                                        interview.getDate() + ".")
                        .build()
        );

        return toResponse(updatedInterview);
    }

    // Cancel an interview
    // Access is restricted to admins by SecurityConfig.
    @Override
    @Transactional
    public void cancelInterview(Long id) {

        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Interview not found"));

        interview.setStatus(InterviewStatus.CANCELLED);

        interviewRepository.save(interview);

        notificationService.createNotification(
                NotificationRequest.builder()
                        .userId(interview.getStudent().getUser().getId())
                        .title("Interview Cancelled")
                        .message(
                                "Your interview for " +
                                        interview.getDrive().getCompany().getName() +
                                        " has been cancelled.")
                        .build()
        );
    }

    // Get currently authenticated user from JWT security context
    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !(authentication.getPrincipal() instanceof User user)) {
            throw new AccessDeniedException(
                    "Authenticated user not found");
        }

        return user;
    }

    // Check whether the current user is an admin
    private boolean isAdmin(User user) {

        return user.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Convert Interview entity to response DTO
    private InterviewResponse toResponse(Interview interview) {

        Student student = interview.getStudent();
        PlacementDrive drive = interview.getDrive();

        return InterviewResponse.builder()
                .id(interview.getId())
                .driveId(drive.getId())
                .companyName(drive.getCompany().getName())
                .role(drive.getRole())
                .studentId(student.getId())
                .studentName(
                        student.getUser().getFirstName() + " " +
                                student.getUser().getLastName())
                .rollNumber(student.getRollNumber())
                .date(interview.getDate())
                .mode(interview.getMode())
                .meetingLink(interview.getMeetingLink())
                .status(interview.getStatus())
                .build();
    }
}
