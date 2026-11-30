package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.AuditLogDTOs.AuditLogDTO;
import org.example.hrms.model.SecurityAuditLog;
import org.example.hrms.repository.SecurityAuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityAuditService {

    private final SecurityAuditLogRepository auditLogRepository;

    @Transactional
    public void logAction(String actorEmail, String actorRole, String actionType, String entityType, Long entityId, String details, String ipAddress) {
        try {
            SecurityAuditLog logEntry = SecurityAuditLog.builder()
                    .actorEmail(actorEmail != null ? actorEmail : "SYSTEM")
                    .actorRole(actorRole != null ? actorRole : "ANONYMOUS")
                    .actionType(actionType)
                    .entityType(entityType)
                    .entityId(entityId)
                    .details(details)
                    .ipAddress(ipAddress != null ? ipAddress : "127.0.0.1")
                    .build();
            auditLogRepository.save(logEntry);
        } catch (Exception e) {
            log.error("Failed to write security audit log", e);
        }
    }

    public List<AuditLogDTO> getRecentAuditLogs(String actionType) {
        List<SecurityAuditLog> logs = (actionType != null && !actionType.isBlank() && !actionType.equalsIgnoreCase("ALL"))
                ? auditLogRepository.findByActionTypeOrderByTimestampDesc(actionType)
                : auditLogRepository.findTop100ByOrderByTimestampDesc();

        return logs.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @PostConstruct
    public void seedInitialAuditLogs() {
        if (auditLogRepository.count() > 0) return;

        List<SecurityAuditLog> sample = List.of(
                SecurityAuditLog.builder().actorEmail("admin@example.com").actorRole("ADMIN").actionType("SALARY_VIEW").entityType("PayrollRecord").entityId(101L).details("Viewed audited salary register for November 2026").ipAddress("192.168.1.10").build(),
                SecurityAuditLog.builder().actorEmail("hr@example.com").actorRole("HR_MANAGER").actionType("COMPA_HIKE").entityType("SalaryGrade").entityId(12L).details("Committed 10% merit increase for high-performing engineer EMP042").ipAddress("192.168.1.25").build(),
                SecurityAuditLog.builder().actorEmail("admin@example.com").actorRole("ADMIN").actionType("MANAGER_TRANSFER").entityType("ReportingAudit").entityId(5L).details("Reassigned 3 direct reports to Lead Architect").ipAddress("192.168.1.10").build(),
                SecurityAuditLog.builder().actorEmail("neha@gmail.com").actorRole("HR_MANAGER").actionType("LETTER_ISSUED").entityType("OfficialLetter").entityId(1L).details("Generated cryptographic Promotion Letter HR/2026/PROM-101").ipAddress("192.168.1.14").build()
        );
        auditLogRepository.saveAll(sample);
        log.info("Seeded initial SOC2 security audit trail entries.");
    }

    private AuditLogDTO mapToDTO(SecurityAuditLog l) {
        return AuditLogDTO.builder()
                .id(l.getId())
                .actorEmail(l.getActorEmail())
                .actorRole(l.getActorRole())
                .actionType(l.getActionType())
                .entityType(l.getEntityType())
                .entityId(l.getEntityId())
                .details(l.getDetails())
                .ipAddress(l.getIpAddress())
                .timestamp(l.getTimestamp())
                .build();
    }
}
