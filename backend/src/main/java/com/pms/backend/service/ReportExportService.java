
package com.pms.backend.service;

import com.pms.backend.dto.response.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportExportService {

    private final AdminReportService reportService;

    private static class ReportData {
        String title;
        List<String> headers;
        List<List<String>> rows;

        ReportData(String title, List<String> headers,
                   List<List<String>> rows) {
            this.title = title;
            this.headers = headers;
            this.rows = rows;
        }
    }

    // =========================
    // PREPARE REPORT DATA
    // =========================

    private ReportData getReportData(String type) {

        return switch (type.toLowerCase()) {

            case "placements" -> {
                PlacementSummaryResponse p =
                        reportService.getPlacementSummary();

                List<String> headers = List.of(
                        "Total Students",
                        "Placed Students",
                        "Unplaced Students",
                        "Placement Percentage",
                        "Total Applications",
                        "Total Drives"
                );

                List<String> row = List.of(
                        String.valueOf(p.getTotalStudents()),
                        String.valueOf(p.getPlacedStudents()),
                        String.valueOf(p.getUnplacedStudents()),
                        p.getPlacementPercentage() + "%",
                        String.valueOf(p.getTotalApplications()),
                        String.valueOf(p.getTotalDrives())
                );

                yield new ReportData(
                        "Placement Summary",
                        headers,
                        List.of(row)
                );
            }

            case "applications" -> {

                List<String> headers = List.of(
                        "Application ID",
                        "Student Name",
                        "Roll Number",
                        "Email",
                        "Branch",
                        "CGPA",
                        "Company",
                        "Role",
                        "Package",
                        "Status",
                        "Applied At"
                );

                List<List<String>> rows =
                        reportService.getApplicationReport()
                                .stream()
                                .map(a -> List.of(
                                        safe(a.getApplicationId()),
                                        safe(a.getStudentName()),
                                        safe(a.getRollNumber()),
                                        safe(a.getEmail()),
                                        safe(a.getBranch()),
                                        safe(a.getCgpa()),
                                        safe(a.getCompanyName()),
                                        safe(a.getRole()),
                                        safe(a.getJobPackage()),
                                        safe(a.getStatus()),
                                        safe(a.getAppliedAt())
                                ))
                                .toList();

                yield new ReportData(
                        "Application Report", headers, rows
                );
            }

            case "drives" -> {

                List<String> headers = List.of(
                        "Drive ID",
                        "Company",
                        "Role",
                        "Package",
                        "Location",
                        "Deadline",
                        "Graduation Year",
                        "Eligible Branches",
                        "Total Applications"
                );

                List<List<String>> rows =
                        reportService.getDriveReport()
                                .stream()
                                .map(d -> List.of(
                                        safe(d.getDriveId()),
                                        safe(d.getCompanyName()),
                                        safe(d.getRole()),
                                        safe(d.getJobPackage()),
                                        safe(d.getJobLocation()),
                                        safe(d.getDeadline()),
                                        safe(d.getGraduationYear()),
                                        String.join(", ",
                                                d.getEligibleBranches()),
                                        safe(d.getTotalApplications())
                                ))
                                .toList();

                yield new ReportData(
                        "Drive Report", headers, rows
                );
            }

            default -> throw new IllegalArgumentException(
                    "Invalid report type. Use placements, applications or drives."
            );
        };
    }

    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }

    // =========================
    // CSV EXPORT
    // =========================

    public byte[] exportCsv(String type) {

        ReportData data = getReportData(type);

        StringBuilder csv = new StringBuilder();

        // UTF-8 BOM for Excel compatibility
        csv.append('\uFEFF');

        csv.append(data.headers.stream()
                .map(this::escapeCsv)
                .reduce((a, b) -> a + "," + b)
                .orElse(""));

        csv.append("\n");

        for (List<String> row : data.rows) {

            csv.append(row.stream()
                    .map(this::escapeCsv)
                    .reduce((a, b) -> a + "," + b)
                    .orElse(""));

            csv.append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {

        if (value == null) return "";

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // =========================
    // EXCEL EXPORT
    // =========================

    public byte[] exportExcel(String type) throws Exception {

        ReportData data = getReportData(type);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Report");

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();

            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            // Header row
            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < data.headers.size(); i++) {

                Cell cell = headerRow.createCell(i);
                cell.setCellValue(data.headers.get(i));
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            for (int i = 0; i < data.rows.size(); i++) {

                Row row = sheet.createRow(i + 1);

                for (int j = 0; j < data.rows.get(i).size(); j++) {

                    row.createCell(j).setCellValue(
                            data.rows.get(i).get(j)
                    );
                }
            }

            // Auto-size columns
            for (int i = 0; i < data.headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(output);

            return output.toByteArray();
        }
    }

    // =========================
    // PDF EXPORT
    // =========================

    public byte[] exportPdf(String type) throws Exception {

        ReportData data = getReportData(type);

        try (ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            Document document = new Document(PageSize.A4.rotate());

            PdfWriter.getInstance(document, output);

            document.open();

            document.add(new Paragraph(
                    "Placement Management System"
            ));

            document.add(new Paragraph(data.title));

            document.add(new Paragraph(" "));

            PdfPTable table =
                    new PdfPTable(data.headers.size());

            table.setWidthPercentage(100);

            // Table headers
            for (String header : data.headers) {
                table.addCell(header);
            }

            // Table data
            for (List<String> row : data.rows) {
                for (String value : row) {
                    table.addCell(value == null ? "" : value);
                }
            }

            document.add(table);
            document.close();

            return output.toByteArray();
        }
    }
}
