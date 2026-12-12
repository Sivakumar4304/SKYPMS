package com.pms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavedDriveResponse {
    private Long id;
    private Long driveId;
    private String companyName;
    private String role;
    private String description;
    private LocalDateTime deadline;
    private LocalDateTime savedAt;
}