package com.pms.backend.dto.request;

import com.pms.backend.enums.InterviewMode;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewRequest {

    @NotNull(message = "Drive ID is required")
    private Long driveId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Interview date is required")
    @Future(message = "Interview date must be in the future")
    private LocalDateTime date;

    @NotNull(message = "Interview mode is required")
    private InterviewMode mode;

    private String meetingLink;
}