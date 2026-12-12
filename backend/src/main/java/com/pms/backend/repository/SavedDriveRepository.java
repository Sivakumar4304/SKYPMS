
package com.pms.backend.repository;

import com.pms.backend.entity.SavedDrive;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedDriveRepository
        extends JpaRepository<SavedDrive, Long> {

    List<SavedDrive> findByStudent_IdOrderBySavedAtDesc(Long studentId);

    Optional<SavedDrive> findByStudent_IdAndPlacementDrive_Id(
            Long studentId,
            Long driveId
    );

    boolean existsByStudent_IdAndPlacementDrive_Id(
            Long studentId,
            Long driveId
    );

    void deleteByStudent_IdAndPlacementDrive_Id(
            Long studentId,
            Long driveId
    );
}
