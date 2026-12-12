
package com.pms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyHiringStatsResponse {

    private Long companyId;
    private String companyName;
    private long verifiedOffers;
    private BigDecimal totalSalary;
}
