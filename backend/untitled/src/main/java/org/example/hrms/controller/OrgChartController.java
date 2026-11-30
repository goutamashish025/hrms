package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.OrgChartDTOs.*;
import org.example.hrms.service.OrgChartService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/org-chart")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class OrgChartController {

    private final OrgChartService orgChartService;

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // 1. Get Hierarchy Tree (All employees can view org chart)
    @GetMapping("/tree")
    public ApiResponse<List<OrgNodeDTO>> getOrganizationTree(@RequestParam(required = false) String department) {
        List<OrgNodeDTO> tree = orgChartService.getOrganizationTree(department);
        return new ApiResponse<>("success", "Hierarchy tree retrieved", tree);
    }

    // 2. Get Span-of-Control Management Metrics (All employees)
    @GetMapping("/span-metrics")
    public ApiResponse<SpanOfControlDTO> getSpanMetrics() {
        SpanOfControlDTO metrics = orgChartService.getSpanOfControlMetrics();
        return new ApiResponse<>("success", "Span of control metrics retrieved", metrics);
    }

    // 3. Manager Re-Routing & Transfer (HR & Admin ONLY)
    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<TransferAuditDTO> transferReporting(@RequestBody TransferManagerRequest request) {
        TransferAuditDTO audit = orgChartService.transferReporting(request, getLoggedInEmail());
        return new ApiResponse<>("success", "Reporting manager re-routed and logged successfully", audit);
    }
}
