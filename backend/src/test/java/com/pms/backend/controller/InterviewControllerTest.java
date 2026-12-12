package com.pms.backend.controller;

import com.pms.backend.dto.request.InterviewRequest;
import com.pms.backend.dto.response.InterviewResponse;
import com.pms.backend.service.InterviewService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterviewControllerTest {

    @Mock
    private InterviewService interviewService;

    @InjectMocks
    private InterviewController controller;

    @Test
    void scheduleInterviewTest() {
        InterviewRequest request = mock(InterviewRequest.class);
        InterviewResponse response = mock(InterviewResponse.class);

        when(interviewService.scheduleInterview(request)).thenReturn(response);

        ResponseEntity<InterviewResponse> result =
                controller.scheduleInterview(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void getInterviewsByStudentTest() {
        List<InterviewResponse> response =
                List.of(mock(InterviewResponse.class));

        when(interviewService.getInterviewsByStudent(1L)).thenReturn(response);

        ResponseEntity<List<InterviewResponse>> result =
                controller.getInterviewsByStudent(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void getInterviewsByDriveTest() {
        List<InterviewResponse> response =
                List.of(mock(InterviewResponse.class));

        when(interviewService.getInterviewsByDrive(1L)).thenReturn(response);

        ResponseEntity<List<InterviewResponse>> result =
                controller.getInterviewsByDrive(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void getInterviewByIdTest() {
        InterviewResponse response = mock(InterviewResponse.class);

        when(interviewService.getInterviewById(1L)).thenReturn(response);

        ResponseEntity<InterviewResponse> result =
                controller.getInterviewById(1L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void updateInterviewTest() {
        InterviewRequest request = mock(InterviewRequest.class);
        InterviewResponse response = mock(InterviewResponse.class);

        when(interviewService.updateInterview(1L, request)).thenReturn(response);

        ResponseEntity<InterviewResponse> result =
                controller.updateInterview(1L, request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void cancelInterviewTest() {
        ResponseEntity<String> result = controller.cancelInterview(1L);

        verify(interviewService).cancelInterview(1L);
        assertEquals("Interview cancelled successfully", result.getBody());
    }
}