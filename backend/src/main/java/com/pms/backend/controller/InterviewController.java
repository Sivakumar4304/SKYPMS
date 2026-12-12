package com.pms.backend.controller;

import com.pms.backend.dto.request.InterviewRequest;
import com.pms.backend.dto.response.InterviewResponse;
import com.pms.backend.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    // Admin - Schedule interview
    @PostMapping
    public ResponseEntity<InterviewResponse> scheduleInterview(
            @Valid @RequestBody InterviewRequest request) {

        return new ResponseEntity<>(
                interviewService.scheduleInterview(request),
                HttpStatus.CREATED
        );
    }

    // Student - View own interviews
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<InterviewResponse>> getInterviewsByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                interviewService.getInterviewsByStudent(studentId)
        );
    }

    // Admin - View interviews for a drive
    @GetMapping("/drive/{driveId}")
    public ResponseEntity<List<InterviewResponse>> getInterviewsByDrive(
            @PathVariable Long driveId) {

        return ResponseEntity.ok(
                interviewService.getInterviewsByDrive(driveId)
        );
    }

    // Get interview by ID
    @GetMapping("/{id}")
    public ResponseEntity<InterviewResponse> getInterviewById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                interviewService.getInterviewById(id)
        );
    }

    // Admin - Reschedule / update interview
    @PutMapping("/{id}")
    public ResponseEntity<InterviewResponse> updateInterview(
            @PathVariable Long id,
            @Valid @RequestBody InterviewRequest request) {

        return ResponseEntity.ok(
                interviewService.updateInterview(id, request)
        );
    }

    // Admin - Cancel interview
    @PutMapping("/{id}/cancel")
    public ResponseEntity<String> cancelInterview(
            @PathVariable Long id) {

        interviewService.cancelInterview(id);

        return ResponseEntity.ok(
                "Interview cancelled successfully"
        );
    }
}