
package com.pms.backend.service.impl;

import com.pms.backend.dto.response.BranchPlacementStatsResponse;
import com.pms.backend.dto.response.CompanyHiringStatsResponse;
import com.pms.backend.dto.response.PlacementStatisticsResponse;
import com.pms.backend.dto.response.StudentOfferCountResponse;
import com.pms.backend.entity.Student;
import com.pms.backend.enums.OfferLetterStatus;
import com.pms.backend.repository.OfferLetterRepository;
import com.pms.backend.repository.StudentRepository;
import com.pms.backend.service.PlacementStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlacementStatisticsServiceImpl
        implements PlacementStatisticsService {

    private final OfferLetterRepository offerLetterRepository;
    private final StudentRepository studentRepository;

    @Override
    public PlacementStatisticsResponse getPlacementStatistics() {

        OfferLetterStatus status = OfferLetterStatus.VERIFIED;

        BigDecimal highestPackage =
                offerLetterRepository.findHighestPackage(status);

        BigDecimal averagePackage =
                offerLetterRepository.findAveragePackage(status);

        long totalOffers =
                offerLetterRepository.countOffersByStatus(status);

        long placedStudents =
                offerLetterRepository.countPlacedStudents(status);

        // Branch-wise placements
        List<BranchPlacementStatsResponse> branchStats =
                new ArrayList<>();

        for (Object[] row :
                offerLetterRepository.findBranchWisePlacements(status)) {

            branchStats.add(BranchPlacementStatsResponse.builder()
                    .branch(row[0].toString())
                    .placedStudents(((Number) row[1]).longValue())
                    .build());
        }

        // Company-wise hiring
        List<CompanyHiringStatsResponse> companyStats =
                new ArrayList<>();

        for (Object[] row :
                offerLetterRepository.findCompanyWiseHiring(status)) {

            companyStats.add(CompanyHiringStatsResponse.builder()
                    .companyId(((Number) row[0]).longValue())
                    .companyName((String) row[1])
                    .verifiedOffers(((Number) row[2]).longValue())
                    .totalSalary(new BigDecimal(row[3].toString()))
                    .build());
        }

        // Offers per student
        List<StudentOfferCountResponse> studentStats =
                new ArrayList<>();

        for (Object[] row :
                offerLetterRepository.findOffersPerStudent(status)) {

            Long studentId = ((Number) row[0]).longValue();

            Student student = studentRepository.findById(studentId)
                    .orElse(null);

            if (student == null) {
                continue;
            }

            studentStats.add(StudentOfferCountResponse.builder()
                    .studentId(studentId)
                    .rollNumber(student.getRollNumber())
                    .branch(student.getBranch().name())
                    .verifiedOffers(((Number) row[1]).longValue())
                    .build());
        }

        return PlacementStatisticsResponse.builder()
                .highestPackage(highestPackage)
                .averagePackage(averagePackage)
                .totalVerifiedOffers(totalOffers)
                .totalPlacedStudents(placedStudents)
                .branchWisePlacements(branchStats)
                .companyWiseHiring(companyStats)
                .offersPerStudent(studentStats)
                .build();
    }
}
