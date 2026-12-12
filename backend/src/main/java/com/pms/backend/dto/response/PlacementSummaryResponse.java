
package com.pms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlacementSummaryResponse {

    private long totalStudents;
    private long placedStudents;
    private long unplacedStudents;
    private double placementPercentage;
    private long totalApplications;
    private long totalDrives;
}
