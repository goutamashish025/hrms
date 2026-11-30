package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.AnalyticsDTOs.*;
import org.example.hrms.service.AnalyticsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // 1. Executive Analytics Dashboard (HR & ADMIN ONLY)
    @GetMapping("/executive")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<ExecutiveDashboardDTO> getExecutiveDashboard() {
        ExecutiveDashboardDTO data = analyticsService.getExecutiveDashboard();
        return new ApiResponse<>("success", "Executive analytics retrieved successfully", data);
    }

    // 2. Statutory Compliance (PF / ESI / PT / TDS) Report (HR & ADMIN ONLY)
    @GetMapping("/compliance")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<StatutoryReportDTO> getStatutoryCompliance(
            @RequestParam(defaultValue = "11") int month,
            @RequestParam(defaultValue = "2026") int year
    ) {
        StatutoryReportDTO report = analyticsService.getStatutoryComplianceReport(month, year);
        return new ApiResponse<>("success", "Statutory compliance report generated", report);
    }

    // 3. Export Statutory ECR / PF CSV Report (HR & ADMIN ONLY)
    @GetMapping("/compliance/export")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ResponseEntity<byte[]> exportComplianceCsv(
            @RequestParam(defaultValue = "11") int month,
            @RequestParam(defaultValue = "2026") int year
    ) {
        StatutoryReportDTO report = analyticsService.getStatutoryComplianceReport(month, year);

        StringBuilder csv = new StringBuilder();
        csv.append("Employee Code,Employee Name,Department,Gross Salary,Basic Pay,Employee PF (12%),Employer PF (12%),Professional Tax,TDS (Tax),Net Disbursed\n");

        for (StatutoryRowDTO r : report.getRecords()) {
            csv.append(String.format("\"%s\",\"%s\",\"%s\",%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f\n",
                    r.getEmployeeCode(),
                    r.getEmployeeName(),
                    r.getDepartment(),
                    r.getGrossSalary(),
                    r.getBasicPay(),
                    r.getPfDeduction(),
                    r.getEmployerPf(),
                    r.getProfessionalTax(),
                    r.getTdsDeduction(),
                    r.getNetDisbursed()
            ));
        }

        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
        String filename = String.format("statutory_compliance_%d_%d.csv", month, year);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }
}
