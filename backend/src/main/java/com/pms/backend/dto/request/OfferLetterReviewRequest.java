
package com.pms.backend.dto.request;

import com.pms.backend.enums.OfferLetterStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OfferLetterReviewRequest(

        @NotNull(message = "Review status is required")
        OfferLetterStatus status,

        @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
        String adminRemarks

) {}
