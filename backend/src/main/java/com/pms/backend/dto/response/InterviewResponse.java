package com.pms.backend.dto.response;

import com.pms.backend.enums.InterviewMode;
import com.pms.backend.enums.InterviewStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InterviewResponse {

    private Long id;

    private Long driveId;
    private String companyName;
    private String role;

    private Long studentId;
    private String studentName;
    private String rollNumber;

    private LocalDateTime date;
    private InterviewMode mode;
    private String meetingLink;
    private InterviewStatus status;
}