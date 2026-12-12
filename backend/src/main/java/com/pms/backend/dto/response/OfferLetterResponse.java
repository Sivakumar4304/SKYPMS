
package com.pms.backend.dto.response;

import com.pms.backend.enums.OfferLetterStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record OfferLetterResponse(
        Long id,
        Long studentId,
        String studentName,
        String rollNumber,
        Long companyId,
        String companyName,
        String offerLetterUrl,
        BigDecimal salary,
        LocalDate joiningDate,
        OfferLetterStatus status,
        String adminRemarks,
        LocalDateTime submittedAt,
        LocalDateTime verifiedAt
) {}
