
package com.pms.backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OfferLetterRequest(

        @NotNull(message = "Company ID is required")
        @Positive(message = "Company ID must be positive")
        Long companyId,

        @NotNull(message = "Salary is required")
        @DecimalMin(
                value = "0.01",
                message = "Salary must be greater than zero"
        )
        BigDecimal salary,

        @NotNull(message = "Joining date is required")
        LocalDate joiningDate

) {}
