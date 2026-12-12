
package com.pms.backend.service;

import com.pms.backend.dto.PlacementDriveRequest;
import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.enums.Branch;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

public interface PlacementDriveService {

    PlacementDrive createDrive(PlacementDriveRequest request);

    PlacementDrive updateDrive(Long id, PlacementDriveRequest request);

    void deleteDrive(Long id);

    PlacementDrive getDriveById(Long id);

    Page<PlacementDrive> getAllDrives(
            int page,
            int size,
            String searchCompany
    );

    // Module 13: Search and Filters
    Page<PlacementDrive> searchDrives(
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
    );
}
