package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.AuditLogDTOs.AuditLogDTO;
import org.example.hrms.service.SecurityAuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SecurityAuditController {

    private final SecurityAuditService auditService;

    // 1. Get SOC2 Security Audit Trail (HR & Admin ONLY)
    @GetMapping("/logs")
    @PreAuthorize("hasAnyRole('HR_MANAGER','ADMIN')")
    public ApiResponse<List<AuditLogDTO>> getAuditLogs(@RequestParam(required = false) String actionType) {
        List<AuditLogDTO> list = auditService.getRecentAuditLogs(actionType);
        return new ApiResponse<>("success", "SOC2 audit logs retrieved", list);
    }
}
