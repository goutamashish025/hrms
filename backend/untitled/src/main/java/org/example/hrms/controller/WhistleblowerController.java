package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.WhistleblowerDTOs.*;
import org.example.hrms.service.WhistleblowerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/whistleblower")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class WhistleblowerController {

    private final WhistleblowerService whistleblowerService;

    // Anonymous filing - open to all
    @PostMapping("/file")
    public ResponseEntity<ApiResponse<ReportPublicStatusDTO>> fileReport(@RequestBody FileReportRequestDTO dto) {
        ReportPublicStatusDTO res = whistleblowerService.fileReport(dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Confidential report filed successfully. Save your Case Token!", res));
    }

    // Anonymous case status tracker by secret caseToken
    @GetMapping("/track/{caseToken}")
    public ResponseEntity<ApiResponse<ReportPublicStatusDTO>> trackReport(@PathVariable String caseToken) {
        ReportPublicStatusDTO res = whistleblowerService.trackByToken(caseToken);
        return ResponseEntity.ok(new ApiResponse<>("success", "Case status retrieved", res));
    }

    // Confidential ICC investigation chamber - HR / Compliance restricted
    @GetMapping("/confidential-reports")
    public ResponseEntity<ApiResponse<List<ConfidentialReportItemDTO>>> getConfidentialReports() {
        List<ConfidentialReportItemDTO> list = whistleblowerService.getAllConfidentialReports();
        return ResponseEntity.ok(new ApiResponse<>("success", "Confidential reports loaded", list));
    }

    @PostMapping("/reports/{id}/investigate")
    public ResponseEntity<ApiResponse<ConfidentialReportItemDTO>> updateInvestigation(
            @PathVariable Long id,
            @RequestBody UpdateInvestigationRequestDTO dto) {
        ConfidentialReportItemDTO res = whistleblowerService.updateInvestigation(id, dto);
        return ResponseEntity.ok(new ApiResponse<>("success", "Case investigation record updated", res));
    }
}
