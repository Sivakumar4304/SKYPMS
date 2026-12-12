
package com.pms.backend.repository;

import com.pms.backend.entity.Company;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.enums.Branch;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PlacementDriveRepositoryTest {

    @Autowired
    private PlacementDriveRepository driveRepository;

    @Autowired
    private CompanyRepository companyRepository;

    private PlacementDrive createDrive() {
        Company company = companyRepository.save(Company.builder()
                .name("Google")
                .build());

        return driveRepository.save(PlacementDrive.builder()
                .company(company)
                .role("Java Developer")
                .jobPackage("10 LPA")
                .jobLocation("Hyderabad")
                .deadline(LocalDateTime.now().plusDays(10))
                .minCgpa(7.0)
                .backlogRestrictions(0)
                .graduationYear(2027)
                .eligibleBranches(List.of(Branch.AIML))
                .build());
    }

    @Test
    void findByCompanyNameTest() {
        createDrive();

        Page<PlacementDrive> result =
                driveRepository.findByCompany_NameContainingIgnoreCase(
                        "google", PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void searchDrivesTest() {
        createDrive();

        Page<PlacementDrive> result = driveRepository.searchDrives(
                "Google",
                "Java",
                "Hyderabad",
                "10 LPA",
                null,
                null,
                2027,
                Branch.AIML,
                PageRequest.of(0, 10)
        );

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void findUpcomingDrivesTest() {
        createDrive();

        List<PlacementDrive> result =
                driveRepository.findUpcomingDrives(LocalDateTime.now());

        assertEquals(1, result.size());
    }

    @Test
    void countTotalDrivesTest() {
        createDrive();

        assertEquals(1, driveRepository.countTotalDrives());
    }
}
