package com.pms.backend.service.impl;

import com.pms.backend.dto.request.OfferLetterRequest;
import com.pms.backend.dto.request.OfferLetterReviewRequest;
import com.pms.backend.dto.response.OfferLetterResponse;
import com.pms.backend.entity.Company;
import com.pms.backend.entity.OfferLetter;
import com.pms.backend.entity.Student;
import com.pms.backend.entity.User;
import com.pms.backend.enums.OfferLetterStatus;
import com.pms.backend.enums.Role;
import com.pms.backend.repository.CompanyRepository;
import com.pms.backend.repository.OfferLetterRepository;
import com.pms.backend.repository.StudentRepository;
import com.pms.backend.repository.UserRepository;
import com.pms.backend.service.CloudinaryService;
import com.pms.backend.service.OfferLetterService;
import com.pms.backend.utils.AuthUtils;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OfferLetterServiceImpl implements OfferLetterService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final OfferLetterRepository offerLetterRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional
    public OfferLetterResponse submitOffer(
            OfferLetterRequest request,
            MultipartFile file) {

        Student student = getCurrentStudent();

        if (request.salary() == null
                || request.salary().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Salary must be greater than zero");
        }

        if (request.joiningDate() == null) {
            throw new IllegalArgumentException(
                    "Joining date is required");
        }

        validatePdf(file);

        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Company not found: " + request.companyId()));

        String uploadedUrl = cloudinaryService.uploadOfferLetter(file);

        try {
            OfferLetter offerLetter = OfferLetter.builder()
                    .student(student)
                    .company(company)
                    .offerLetterUrl(uploadedUrl)
                    .salary(request.salary())
                    .joiningDate(request.joiningDate())
                    .status(OfferLetterStatus.PENDING)
                    .build();

            OfferLetter saved = offerLetterRepository.save(offerLetter);

            return toResponse(saved);

        } catch (RuntimeException exception) {
            try {
                cloudinaryService.deleteFile(uploadedUrl, "raw");
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfferLetterResponse> getMyOffers() {
        Student student = getCurrentStudent();

        return offerLetterRepository.findByStudentId(student.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OfferLetterResponse getMyOfferById(Long offerId) {
        Student student = getCurrentStudent();

        OfferLetter offerLetter = offerLetterRepository.findById(offerId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Offer letter not found: " + offerId));

        if (!offerLetter.getStudent().getId().equals(student.getId())) {
            throw new AccessDeniedException(
                    "You cannot access another student's offer letter");
        }

        return toResponse(offerLetter);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfferLetterResponse> getAllOffers() {
        requireAdmin();

        return offerLetterRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public OfferLetterResponse reviewOffer(
            Long offerId,
            OfferLetterReviewRequest request) {

        requireAdmin();

        if (request.status() == null
                || request.status() == OfferLetterStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Review status must be VERIFIED or REJECTED");
        }

        if (request.status() == OfferLetterStatus.REJECTED
                && (request.adminRemarks() == null
                || request.adminRemarks().isBlank())) {
            throw new IllegalArgumentException(
                    "Remarks are required when rejecting an offer letter");
        }

        OfferLetter offerLetter = offerLetterRepository.findById(offerId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Offer letter not found: " + offerId));

        if (offerLetter.getStatus() != OfferLetterStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending offer letters can be reviewed");
        }

        offerLetter.setStatus(request.status());
        offerLetter.setAdminRemarks(request.adminRemarks());
        offerLetter.setVerifiedAt(LocalDateTime.now());

        OfferLetter updated = offerLetterRepository.save(offerLetter);

        return toResponse(updated);
    }

    private Student getCurrentStudent() {
        User user = getCurrentUser();

        if (user.getRole() != Role.STUDENT) {
            throw new AccessDeniedException(
                    "Only students can access their own offer letters");
        }

        return studentRepository.findByUser_Email(user.getEmail())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Student profile not found"));
    }

    private void requireAdmin() {
        User user = getCurrentUser();

        if (user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can review offer letters");
        }
    }

    private User getCurrentUser() {
        String email = AuthUtils.getLoggedInUserEmail();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Authenticated user not found"));
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Offer letter PDF is required");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Offer letter must not exceed 5 MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null
                || !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "Only PDF files are allowed");
        }

        try (var inputStream = file.getInputStream()) {
            byte[] signature = inputStream.readNBytes(5);

            if (signature.length != 5
                    || signature[0] != '%'
                    || signature[1] != 'P'
                    || signature[2] != 'D'
                    || signature[3] != 'F'
                    || signature[4] != '-') {
                throw new IllegalArgumentException(
                        "The uploaded file is not a valid PDF file");
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to read the uploaded PDF", exception);
        }
    }

    private OfferLetterResponse toResponse(OfferLetter offerLetter) {
        Student student = offerLetter.getStudent();
        User studentUser = student.getUser();

        String studentName = (
                studentUser.getFirstName() + " "
                        + (studentUser.getLastName() == null
                        ? ""
                        : studentUser.getLastName())
        ).trim();

        return new OfferLetterResponse(
                offerLetter.getId(),
                student.getId(),
                studentName,
                student.getRollNumber(),
                offerLetter.getCompany().getId(),
                offerLetter.getCompany().getName(),
                offerLetter.getOfferLetterUrl(),
                offerLetter.getSalary(),
                offerLetter.getJoiningDate(),
                offerLetter.getStatus(),
                offerLetter.getAdminRemarks(),
                offerLetter.getSubmittedAt(),
                offerLetter.getVerifiedAt()
        );
    }
}