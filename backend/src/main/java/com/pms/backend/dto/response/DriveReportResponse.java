
package com.pms.backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriveReportResponse {

    private Long driveId;
    private String companyName;
    private String role;
    private String jobPackage;
    private String jobLocation;
    private LocalDateTime deadline;
    private Integer graduationYear;
    private List<String> eligibleBranches;
    private long totalApplications;
}
