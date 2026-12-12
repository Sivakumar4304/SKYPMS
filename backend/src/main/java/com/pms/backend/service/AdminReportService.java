
package com.pms.backend.service;

import com.pms.backend.dto.response.*;
import com.pms.backend.entity.*;
import com.pms.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminReportService {

    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;
    private final PlacementDriveRepository driveRepository;

    // =========================
    // PLACEMENT SUMMARY
    // =========================

    public PlacementSummaryResponse getPlacementSummary() {

        long totalStudents = studentRepository.count();
        long placedStudents = studentRepository.countPlacedStudents();
        long unplacedStudents = totalStudents - placedStudents;

        double percentage = totalStudents == 0
                ? 0.0
                : (placedStudents * 100.0) / totalStudents;

        long totalApplications = applicationRepository.count();
        long totalDrives = driveRepository.countTotalDrives();

        return PlacementSummaryResponse.builder()
                .totalStudents(totalStudents)
                .placedStudents(placedStudents)
                .unplacedStudents(unplacedStudents)
                .placementPercentage(
                        Math.round(percentage * 100.0) / 100.0
                )
                .totalApplications(totalApplications)
                .totalDrives(totalDrives)
                .build();
    }

    // =========================
    // APPLICATION REPORT
    // =========================

    public List<ApplicationReportResponse> getApplicationReport() {

        return applicationRepository.findAll()
                .stream()
                .map(application -> {

                    Student student = application.getStudent();
                    User user = student.getUser();
                    PlacementDrive drive = application.getDrive();

                    return ApplicationReportResponse.builder()
                            .applicationId(application.getId())
                            .studentName(
                                    user.getFirstName() + " " +
                                            (user.getLastName() == null
                                                    ? ""
                                                    : user.getLastName())
                            )
                            .rollNumber(student.getRollNumber())
                            .email(user.getEmail())
                            .branch(student.getBranch().name())
                            .cgpa(student.getCgpa())
                            .companyName(drive.getCompany().getName())
                            .role(drive.getRole())
                            .jobPackage(drive.getJobPackage())
                            .status(application.getStatus().name())
                            .appliedAt(application.getAppliedAt())
                            .build();
                })
                .toList();
    }

    // =========================
    // DRIVE REPORT
    // =========================

    public List<DriveReportResponse> getDriveReport() {

        Map<Long, Long> applicationCounts =
                applicationRepository.findAll()
                        .stream()
                        .collect(Collectors.groupingBy(
                                application -> application.getDrive().getId(),
                                Collectors.counting()
                        ));

        return driveRepository.findAll()
                .stream()
                .map(drive -> DriveReportResponse.builder()
                        .driveId(drive.getId())
                        .companyName(drive.getCompany().getName())
                        .role(drive.getRole())
                        .jobPackage(drive.getJobPackage())
                        .jobLocation(drive.getJobLocation())
                        .deadline(drive.getDeadline())
                        .graduationYear(drive.getGraduationYear())
                        .eligibleBranches(
                                drive.getEligibleBranches()
                                        .stream()
                                        .map(Enum::name)
                                        .toList()
                        )
                        .totalApplications(
                                applicationCounts.getOrDefault(
                                        drive.getId(), 0L
                                )
                        )
                        .build()
                )
                .toList();
    }
}
