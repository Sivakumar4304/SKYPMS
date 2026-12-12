
package com.pms.backend.controller;

import com.pms.backend.dto.response.*;
import com.pms.backend.service.AdminReportService;
import com.pms.backend.service.ReportExportService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final AdminReportService adminReportService;
    private final ReportExportService reportExportService;

    // =========================
    // REPORT APIs
    // =========================

    @GetMapping("/placements")
    public PlacementSummaryResponse getPlacementSummary() {
        return adminReportService.getPlacementSummary();
    }

    @GetMapping("/applications")
    public List<ApplicationReportResponse> getApplicationReport() {
        return adminReportService.getApplicationReport();
    }

    @GetMapping("/drives")
    public List<DriveReportResponse> getDriveReport() {
        return adminReportService.getDriveReport();
    }

    // =========================
    // EXPORT APIs
    // =========================

    @GetMapping("/export/{type}/{format}")
    public ResponseEntity<byte[]> exportReport(
            @PathVariable String type,
            @PathVariable String format
    ) throws Exception {

        byte[] file;
        String contentType;
        String extension;

        switch (format.toLowerCase()) {

            case "csv" -> {
                file = reportExportService.exportCsv(type);
                contentType = "text/csv";
                extension = "csv";
            }

            case "excel", "xlsx" -> {
                file = reportExportService.exportExcel(type);
                contentType =
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                extension = "xlsx";
            }

            case "pdf" -> {
                file = reportExportService.exportPdf(type);
                contentType = "application/pdf";
                extension = "pdf";
            }

            default -> throw new IllegalArgumentException(
                    "Invalid format. Use csv, excel or pdf."
            );
        }

        String filename =
                type.toLowerCase() + "-report." + extension;

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.parseMediaType(contentType)
        );

        headers.setContentDispositionFormData(
                "attachment", filename
        );

        headers.setContentLength(file.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(file);
    }
}
