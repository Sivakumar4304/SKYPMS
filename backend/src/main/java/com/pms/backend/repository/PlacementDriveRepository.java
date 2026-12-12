
package com.pms.backend.repository;

import com.pms.backend.entity.PlacementDrive;
import com.pms.backend.enums.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PlacementDriveRepository
        extends JpaRepository<PlacementDrive, Long> {

    Page<PlacementDrive> findByCompany_NameContainingIgnoreCase(
            String companyName,
            Pageable pageable
    );

    @Query("""
        SELECT DISTINCT d
        FROM PlacementDrive d
        JOIN d.company c
        WHERE
            (:company IS NULL OR
                LOWER(c.name) LIKE LOWER(CONCAT('%', :company, '%')))
        AND (:role IS NULL OR
                LOWER(d.role) LIKE LOWER(CONCAT('%', :role, '%')))
        AND (:location IS NULL OR
                LOWER(d.jobLocation) LIKE LOWER(CONCAT('%', :location, '%')))
        AND (:packageText IS NULL OR
                LOWER(d.jobPackage) LIKE LOWER(CONCAT('%', :packageText, '%')))
        AND (:deadlineBefore IS NULL OR
                d.deadline <= :deadlineBefore)
        AND (:deadlineAfter IS NULL OR
                d.deadline >= :deadlineAfter)
        AND (:graduationYear IS NULL OR
                d.graduationYear = :graduationYear)
        AND (:branch IS NULL OR
                :branch MEMBER OF d.eligibleBranches)
        """)
    Page<PlacementDrive> searchDrives(
            @Param("company") String company,
            @Param("role") String role,
            @Param("location") String location,
            @Param("packageText") String packageText,
            @Param("deadlineBefore") LocalDateTime deadlineBefore,
            @Param("deadlineAfter") LocalDateTime deadlineAfter,
            @Param("graduationYear") Integer graduationYear,
            @Param("branch") Branch branch,
            Pageable pageable
    );

    @Query("""
        SELECT d
        FROM PlacementDrive d
        WHERE d.deadline > :now
        ORDER BY d.deadline ASC
    """)
    List<PlacementDrive> findUpcomingDrives(
            @Param("now") LocalDateTime now
    );

    // =========================
    // ADMIN REPORTS
    // =========================

    // Total placement drives
    @Query("SELECT COUNT(d) FROM PlacementDrive d")
    long countTotalDrives();
}
