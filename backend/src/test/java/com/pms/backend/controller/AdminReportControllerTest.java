package com.pms.backend.controller;

import com.pms.backend.dto.response.*;
import com.pms.backend.service.AdminReportService;
import com.pms.backend.service.ReportExportService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminReportControllerTest {

    @Mock
    private AdminReportService adminReportService;

    @Mock
    private ReportExportService reportExportService;

    @InjectMocks
    private AdminReportController controller;

    @Test
    void getPlacementSummaryTest() {
        PlacementSummaryResponse response = mock(PlacementSummaryResponse.class);
        when(adminReportService.getPlacementSummary()).thenReturn(response);

        assertEquals(response, controller.getPlacementSummary());
    }

    @Test
    void getApplicationReportTest() {
        List<ApplicationReportResponse> response =
                List.of(mock(ApplicationReportResponse.class));
        when(adminReportService.getApplicationReport()).thenReturn(response);

        assertEquals(response, controller.getApplicationReport());
    }

    @Test
    void getDriveReportTest() {
        List<DriveReportResponse> response =
                List.of(mock(DriveReportResponse.class));
        when(adminReportService.getDriveReport()).thenReturn(response);

        assertEquals(response, controller.getDriveReport());
    }

    @Test
    void exportCsvTest() throws Exception {
        byte[] data = "report".getBytes();
        when(reportExportService.exportCsv("placements")).thenReturn(data);

        var result = controller.exportReport("placements", "csv");

        assertEquals(data.length, result.getBody().length);
        verify(reportExportService).exportCsv("placements");
    }
}