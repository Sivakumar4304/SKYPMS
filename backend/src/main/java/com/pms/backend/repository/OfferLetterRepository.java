
package com.pms.backend.repository;

import com.pms.backend.entity.OfferLetter;
import com.pms.backend.enums.OfferLetterStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface OfferLetterRepository
        extends JpaRepository<OfferLetter, Long> {

    // Existing Offer Letter methods

    List<OfferLetter> findByStudentId(Long studentId);

    List<OfferLetter> findByStatus(OfferLetterStatus status);

    List<OfferLetter> findByCompanyId(Long companyId);

    boolean existsByIdAndStudentId(Long id, Long studentId);

    // Module 12: Highest Package

    @Query("""
            SELECT COALESCE(MAX(o.salary), 0)
            FROM OfferLetter o
            WHERE o.status = :status
            """)
    BigDecimal findHighestPackage(
            @Param("status") OfferLetterStatus status
    );

    // Module 12: Average Package

    @Query("""
            SELECT COALESCE(AVG(o.salary), 0)
            FROM OfferLetter o
            WHERE o.status = :status
            """)
    BigDecimal findAveragePackage(
            @Param("status") OfferLetterStatus status
    );

    // Module 12: Total Verified Offers

    @Query("""
            SELECT COUNT(o)
            FROM OfferLetter o
            WHERE o.status = :status
            """)
    long countOffersByStatus(
            @Param("status") OfferLetterStatus status
    );

    // Module 12: Total Unique Placed Students

    @Query("""
            SELECT COUNT(DISTINCT o.student.id)
            FROM OfferLetter o
            WHERE o.status = :status
            """)
    long countPlacedStudents(
            @Param("status") OfferLetterStatus status
    );

    // Module 12: Company-wise Hiring
    // Object[]: company ID, company name, offer count, salary total

    @Query("""
            SELECT o.company.id,
                   o.company.name,
                   COUNT(o.id),
                   COALESCE(SUM(o.salary), 0)
            FROM OfferLetter o
            WHERE o.status = :status
            GROUP BY o.company.id, o.company.name
            ORDER BY COUNT(o.id) DESC
            """)
    List<Object[]> findCompanyWiseHiring(
            @Param("status") OfferLetterStatus status
    );

    // Module 12: Offers per Student
    // Object[]: student ID, verified offer count

    @Query("""
            SELECT o.student.id, COUNT(o.id)
            FROM OfferLetter o
            WHERE o.status = :status
            GROUP BY o.student.id
            ORDER BY COUNT(o.id) DESC
            """)
    List<Object[]> findOffersPerStudent(
            @Param("status") OfferLetterStatus status
    );

    // Module 12: Branch-wise Placements
    // Object[]: branch enum, number of unique placed students

    @Query("""
            SELECT o.student.branch,
                   COUNT(DISTINCT o.student.id)
            FROM OfferLetter o
            WHERE o.status = :status
            GROUP BY o.student.branch
            ORDER BY COUNT(DISTINCT o.student.id) DESC
            """)
    List<Object[]> findBranchWisePlacements(
            @Param("status") OfferLetterStatus status
    );
}
