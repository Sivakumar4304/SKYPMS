
package com.pms.backend.controller;

import com.pms.backend.dto.response.ApplicationResponse;
import com.pms.backend.enums.ApplicationStatus;
import com.pms.backend.service.ApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationControllerTest {

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private ApplicationController controller;

    @Test
    void applyForDriveTest() {
        ApplicationResponse response = mock(ApplicationResponse.class);

        when(applicationService.applyForDrive(1L, 2L))
                .thenReturn(response);

        assertEquals(response, controller.applyForDrive(1L, 2L));

        verify(applicationService).applyForDrive(1L, 2L);
    }

    @Test
    void withdrawApplicationTest() {
        String result = controller.withdrawApplication(1L);

        verify(applicationService).withdrawApplication(1L);
        assertEquals("Application withdrawn successfully", result);
    }

    @Test
    void getApplicationsByStudentTest() {
        List<ApplicationResponse> applications =
                List.of(mock(ApplicationResponse.class));

        when(applicationService.getApplicationsByStudent(1L))
                .thenReturn(applications);

        assertEquals(applications,
                controller.getApplicationsByStudent(1L));

        verify(applicationService).getApplicationsByStudent(1L);
    }

    @Test
    void getApplicationsByDriveTest() {
        List<ApplicationResponse> applications =
                List.of(mock(ApplicationResponse.class));

        when(applicationService.getApplicationsByDrive(2L))
                .thenReturn(applications);

        assertEquals(applications,
                controller.getApplicationsByDrive(2L));

        verify(applicationService).getApplicationsByDrive(2L);
    }

    @Test
    void updateApplicationStatusTest() {
        ApplicationResponse response = mock(ApplicationResponse.class);

        when(applicationService.updateApplicationStatus(
                1L, ApplicationStatus.SHORTLISTED))
                .thenReturn(response);

        assertEquals(response,
                controller.updateApplicationStatus(
                        1L, ApplicationStatus.SHORTLISTED));

        verify(applicationService).updateApplicationStatus(
                1L, ApplicationStatus.SHORTLISTED);
    }
}
