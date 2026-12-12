
package com.pms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlacementStatisticsResponse {

    private BigDecimal highestPackage;
    private BigDecimal averagePackage;

    private long totalVerifiedOffers;
    private long totalPlacedStudents;

    private List<BranchPlacementStatsResponse> branchWisePlacements;
    private List<CompanyHiringStatsResponse> companyWiseHiring;
    private List<StudentOfferCountResponse> offersPerStudent;
}
