
package com.pms.backend.service.impl;

import com.pms.backend.dto.PlacementDriveRequest;
import com.pms.backend.entity.Company;
import com.pms.backend.entity.Form;
import com.pms.backend.entity.FormField;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.entity.Student;

import com.pms.backend.enums.Branch;
import com.pms.backend.enums.FieldType;
import com.pms.backend.enums.FormStatus;
import com.pms.backend.enums.AuditAction;

import com.pms.backend.repository.CompanyRepository;
import com.pms.backend.repository.FormRepository;
import com.pms.backend.repository.PlacementDriveRepository;
import com.pms.backend.repository.StudentRepository;

import com.pms.backend.service.EmailService;
import com.pms.backend.service.PlacementDriveService;
import com.pms.backend.service.AuditLogService;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlacementDriveServiceImpl implements PlacementDriveService {

    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final FormRepository formRepository;
    private final StudentRepository studentRepository;
    private final EmailService emailService;
    private final AuditLogService auditLogService;

    private static final Logger log =
            LoggerFactory.getLogger(PlacementDriveServiceImpl.class);

    // CREATE DRIVE
    @Override
    @Transactional
    public PlacementDrive createDrive(PlacementDriveRequest request) {

        log.info("========== CREATE DRIVE STARTED ==========");

        Company company = companyRepository
                .findById(request.getCompanyId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Company not found with id: " +
                                        request.getCompanyId()
                        )
                );

        PlacementDrive drive = PlacementDrive.builder()
                .company(company)
                .role(request.getRole())
                .jobPackage(request.getJobPackage())
                .jobLocation(request.getJobLocation())
                .deadline(request.getDeadline())
                .driveDescription(request.getDriveDescription())
                .jobDescription(request.getJobDescription())
                .recruitmentProcess(request.getRecruitmentProcess())
                .requiredSkills(request.getRequiredSkills())
                .minCgpa(request.getMinCgpa())
                .backlogRestrictions(request.getBacklogRestrictions())
                .graduationYear(request.getGraduationYear())
                .eligibleBranches(request.getEligibleBranches())
                .build();

        PlacementDrive savedDrive = driveRepository.save(drive);

        Form form = Form.builder()
                .title(
                        company.getName() + " - " +
                                savedDrive.getRole() +
                                " Application Form"
                )
                .description(
                        "Complete this form to apply for the placement drive."
                )
                .status(FormStatus.PUBLISHED)
                .placementDrive(savedDrive)
                .build();

        List<FormField> fields = List.of(
                createDefaultField(
                        form, "Full Name", FieldType.TEXT,
                        true, "Enter your full name", 1
                ),
                createDefaultField(
                        form, "Email", FieldType.EMAIL,
                        true, "Enter your email address", 2
                ),
                createDefaultField(
                        form, "Roll Number", FieldType.TEXT,
                        true, "Enter your college roll number", 3
                ),
                createDefaultField(
                        form, "Branch", FieldType.TEXT,
                        true, "Enter your branch", 4
                ),
                createDefaultField(
                        form, "CGPA", FieldType.NUMBER,
                        true, "Enter your CGPA", 5
                ),
                createDefaultField(
                        form, "Resume URL", FieldType.TEXT,
                        true, "Paste your resume link", 6
                )
        );

        form.setFields(fields);
        formRepository.save(form);

        // MODULE 17: AUDIT LOG
        auditLogService.log(
                AuditAction.DRIVE_CREATED,
                "Admin created placement drive: " + savedDrive.getId()
        );

        log.info("Drive and application form saved successfully.");

        notifyEligibleStudents(savedDrive, company.getName());

        return savedDrive;
    }

    // CREATE DEFAULT FORM FIELD
    private FormField createDefaultField(
            Form form,
            String label,
            FieldType fieldType,
            boolean required,
            String placeholder,
            int displayOrder
    ) {

        return FormField.builder()
                .form(form)
                .label(label)
                .fieldType(fieldType)
                .required(required)
                .placeholder(placeholder)
                .displayOrder(displayOrder)
                .build();
    }

    // MODULE 16: EMAIL NOTIFICATIONS
    private void notifyEligibleStudents(
            PlacementDrive drive,
            String companyName
    ) {

        List<Student> allStudents = studentRepository.findAll();

        List<String> eligibleEmails = allStudents
                .stream()
                .filter(student -> isEligibleForDrive(student, drive))
                .filter(student -> student.getUser() != null)
                .map(student -> student.getUser().getEmail())
                .filter(email -> email != null && !email.isBlank())
                .distinct()
                .collect(Collectors.toList());

        String role = drive.getRole();
        String jobPackage = drive.getJobPackage();
        String jobLocation = drive.getJobLocation();
        LocalDateTime deadline = drive.getDeadline();

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        log.info(
                                "Sending new drive emails to {} eligible students",
                                eligibleEmails.size()
                        );

                        for (String email : eligibleEmails) {

                            try {
                                emailService.sendNewDriveEmail(
                                        email,
                                        companyName,
                                        role,
                                        jobPackage,
                                        jobLocation,
                                        deadline
                                );

                                log.info(
                                        "New drive email sent successfully to {}",
                                        email
                                );

                            } catch (Exception exception) {
                                log.error(
                                        "Failed to send new drive email to {}",
                                        email,
                                        exception
                                );
                            }
                        }
                    }
                }
        );
    }

    // CHECK DRIVE ELIGIBILITY
    private boolean isEligibleForDrive(
            Student student,
            PlacementDrive drive
    ) {

        if (drive.getDeadline() != null &&
                drive.getDeadline().isBefore(LocalDateTime.now())) {
            return false;
        }

        if (drive.getEligibleBranches() != null &&
                !drive.getEligibleBranches().isEmpty() &&
                !drive.getEligibleBranches().contains(student.getBranch())) {
            return false;
        }

        if (drive.getMinCgpa() != null &&
                student.getCgpa() < drive.getMinCgpa()) {
            return false;
        }

        if (drive.getBacklogRestrictions() != null &&
                student.getBacklogs() > drive.getBacklogRestrictions()) {
            return false;
        }

        if (drive.getGraduationYear() != null &&
                !Objects.equals(
                        drive.getGraduationYear(),
                        student.getGraduationYear()
                )) {
            return false;
        }

        return true;
    }

    // UPDATE DRIVE
    @Override
    @Transactional
    public PlacementDrive updateDrive(
            Long id,
            PlacementDriveRequest request
    ) {

        PlacementDrive drive = getDriveById(id);

        Company company = companyRepository
                .findById(request.getCompanyId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Company not found with id: " +
                                        request.getCompanyId()
                        )
                );

        drive.setCompany(company);
        drive.setRole(request.getRole());
        drive.setJobPackage(request.getJobPackage());
        drive.setJobLocation(request.getJobLocation());
        drive.setDeadline(request.getDeadline());
        drive.setDriveDescription(request.getDriveDescription());
        drive.setJobDescription(request.getJobDescription());
        drive.setRecruitmentProcess(request.getRecruitmentProcess());
        drive.setRequiredSkills(request.getRequiredSkills());
        drive.setMinCgpa(request.getMinCgpa());
        drive.setBacklogRestrictions(request.getBacklogRestrictions());
        drive.setGraduationYear(request.getGraduationYear());

        if (drive.getEligibleBranches() != null) {

            drive.getEligibleBranches().clear();

            if (request.getEligibleBranches() != null) {
                drive.getEligibleBranches()
                        .addAll(request.getEligibleBranches());
            }

        } else {
            drive.setEligibleBranches(request.getEligibleBranches());
        }

        return driveRepository.save(drive);
    }

    // DELETE DRIVE
    @Override
    @Transactional
    public void deleteDrive(Long id) {

        PlacementDrive drive = getDriveById(id);

        driveRepository.delete(drive);

        // MODULE 17: AUDIT LOG
        auditLogService.log(
                AuditAction.DRIVE_DELETED,
                "Admin deleted placement drive: " + id
        );
    }

    // GET DRIVE BY ID
    @Override
    public PlacementDrive getDriveById(Long id) {

        return driveRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Placement Drive not found with id: " + id
                        )
                );
    }

    // GET ALL DRIVES
    @Override
    public Page<PlacementDrive> getAllDrives(
            int page,
            int size,
            String searchCompany
    ) {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("deadline").descending()
        );

        if (searchCompany != null && !searchCompany.isBlank()) {
            return driveRepository.findByCompany_NameContainingIgnoreCase(
                    searchCompany.trim(),
                    pageable
            );
        }

        return driveRepository.findAll(pageable);
    }

    // MODULE 13: SEARCH AND FILTERS
    @Override
    public Page<PlacementDrive> searchDrives(
            int page,
            int size,
            String company,
            String role,
            String location,
            String packageText,
            LocalDateTime deadlineBefore,
            LocalDateTime deadlineAfter,
            Integer graduationYear,
            Branch branch
    ) {

        validatePagination(page, size);

        if (deadlineBefore != null &&
                deadlineAfter != null &&
                deadlineAfter.isAfter(deadlineBefore)) {

            throw new IllegalArgumentException(
                    "deadlineAfter must not be later than deadlineBefore"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("deadline").descending()
        );

        return driveRepository.searchDrives(
                normalize(company),
                normalize(role),
                normalize(location),
                normalize(packageText),
                deadlineBefore,
                deadlineAfter,
                graduationYear,
                branch,
                pageable
        );
    }

    private String normalize(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private void validatePagination(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }
    }
}
