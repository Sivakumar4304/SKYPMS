package com.pms.backend.service;

import com.pms.backend.dto.request.InterviewRequest;
import com.pms.backend.dto.response.InterviewResponse;

import java.util.List;

public interface InterviewService {

    InterviewResponse scheduleInterview(InterviewRequest request);

    List<InterviewResponse> getInterviewsByStudent(Long studentId);

    List<InterviewResponse> getInterviewsByDrive(Long driveId);

    InterviewResponse getInterviewById(Long id);

    InterviewResponse updateInterview(Long id, InterviewRequest request);

    void cancelInterview(Long id);
}