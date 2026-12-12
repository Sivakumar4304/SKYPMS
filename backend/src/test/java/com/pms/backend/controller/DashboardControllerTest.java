package com.pms.backend.controller;

import com.pms.backend.dto.response.*;
import com.pms.backend.service.DashboardService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController controller;

    @Test
    void getAdminDashboardTest() {
        AdminDashboardResponse response = mock(AdminDashboardResponse.class);
        when(dashboardService.getAdminDashboard()).thenReturn(response);

        assertEquals(response, controller.getAdminDashboard());
    }

    @Test
    void getApplicationsPerDriveTest() {
        List<DriveApplicationStatsResponse> response =
                List.of(mock(DriveApplicationStatsResponse.class));

        when(dashboardService.getApplicationsPerDrive()).thenReturn(response);

        assertEquals(response, controller.getApplicationsPerDrive());
    }

    @Test
    void getApplicationsPerCompanyTest() {
        List<CompanyApplicationStatsResponse> response =
                List.of(mock(CompanyApplicationStatsResponse.class));

        when(dashboardService.getApplicationsPerCompany()).thenReturn(response);

        assertEquals(response, controller.getApplicationsPerCompany());
    }

    @Test
    void getStudentDashboardTest() {
        StudentDashboardResponse response = mock(StudentDashboardResponse.class);
        when(dashboardService.getStudentDashboard(1L)).thenReturn(response);

        assertEquals(response, controller.getStudentDashboard(1L));
    }
}