package com.pms.backend.service.impl;

import com.pms.backend.dto.response.SavedDriveResponse;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.entity.SavedDrive;
import com.pms.backend.entity.Student;
import com.pms.backend.repository.PlacementDriveRepository;
import com.pms.backend.repository.SavedDriveRepository;
import com.pms.backend.repository.StudentRepository;
import com.pms.backend.service.SavedDriveService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SavedDriveServiceImpl implements SavedDriveService {

    private final SavedDriveRepository savedDriveRepository;
    private final StudentRepository studentRepository;
    private final PlacementDriveRepository placementDriveRepository;

    private Student getCurrentStudent() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().equals("anonymousUser")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }

        String email = authentication.getName();

        return studentRepository.findByUser_Email(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found"
                ));
    }

    private SavedDriveResponse toResponse(SavedDrive savedDrive) {
        PlacementDrive drive = savedDrive.getPlacementDrive();

        return SavedDriveResponse.builder()
                .id(savedDrive.getId())
                .driveId(drive.getId())
                .companyName(
                        drive.getCompany() != null
                                ? drive.getCompany().getName()
                                : "Company"
                )
                .role(drive.getRole())
                .description(drive.getDriveDescription())
                .deadline(drive.getDeadline())
                .savedAt(savedDrive.getSavedAt())
                .build();
    }

    @Override
    public SavedDriveResponse saveDrive(Long driveId) {
        Student student = getCurrentStudent();

        PlacementDrive drive = placementDriveRepository.findById(driveId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Placement drive not found"
                ));

        if (savedDriveRepository.existsByStudent_IdAndPlacementDrive_Id(
                student.getId(), driveId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Drive already saved"
            );
        }

        SavedDrive savedDrive = SavedDrive.builder()
                .student(student)
                .placementDrive(drive)
                .build();

        return toResponse(savedDriveRepository.save(savedDrive));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavedDriveResponse> getSavedDrives() {
        Student student = getCurrentStudent();

        return savedDriveRepository
                .findByStudent_IdOrderBySavedAtDesc(student.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public void removeSavedDrive(Long driveId) {
        Student student = getCurrentStudent();

        SavedDrive savedDrive = savedDriveRepository
                .findByStudent_IdAndPlacementDrive_Id(
                        student.getId(), driveId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Saved drive not found"
                ));

        savedDriveRepository.delete(savedDrive);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDriveSaved(Long driveId) {
        Student student = getCurrentStudent();

        return savedDriveRepository
                .existsByStudent_IdAndPlacementDrive_Id(
                        student.getId(), driveId
                );
    }
}