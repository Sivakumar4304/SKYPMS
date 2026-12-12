
package com.pms.backend.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationReportResponse {

    private Long applicationId;
    private String studentName;
    private String rollNumber;
    private String email;
    private String branch;
    private Double cgpa;
    private String companyName;
    private String role;
    private String jobPackage;
    private String status;
    private LocalDateTime appliedAt;
}
