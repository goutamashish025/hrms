package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.WhistleblowerDTOs.*;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.model.WhistleblowerReport;
import org.example.hrms.repository.WhistleblowerReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WhistleblowerService {

    private final WhistleblowerReportRepository reportRepository;

    @Transactional
    public ReportPublicStatusDTO fileReport(FileReportRequestDTO dto) {
        String token = "WB-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase() + "-2026";

        WhistleblowerReport report = WhistleblowerReport.builder()
                .caseToken(token)
                .category(dto.getCategory())
                .incidentDate(dto.getIncidentDate() != null ? dto.getIncidentDate() : LocalDate.now().minusDays(3))
                .description(dto.getDescription())
                .priority(dto.getPriority() != null ? dto.getPriority() : "HIGH")
                .investigationStatus("UNDER_INVESTIGATION")
                .assignedOfficer("Internal Complaints Committee (ICC)")
                .createdAt(LocalDateTime.now())
                .build();

        return toPublicDTO(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public ReportPublicStatusDTO trackByToken(String caseToken) {
        WhistleblowerReport report = reportRepository.findByCaseToken(caseToken.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("No case found with tracking token: " + caseToken));

        return toPublicDTO(report);
    }

    @Transactional
    public List<ConfidentialReportItemDTO> getAllConfidentialReports() {
        List<WhistleblowerReport> list = reportRepository.findAll();
        if (list.isEmpty()) {
            list = seedDefaultReports();
        }
        return list.stream().sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::toConfidentialDTO).collect(Collectors.toList());
    }

    @Transactional
    public ConfidentialReportItemDTO updateInvestigation(Long id, UpdateInvestigationRequestDTO dto) {
        WhistleblowerReport report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        report.setInvestigationStatus(dto.getStatus());
        if (dto.getNotes() != null) report.setInvestigationNotes(dto.getNotes());
        if (dto.getResolutionSummary() != null) {
            report.setResolutionSummary(dto.getResolutionSummary());
            if ("RESOLVED".equalsIgnoreCase(dto.getStatus())) {
                report.setResolvedAt(LocalDateTime.now());
            }
        }

        return toConfidentialDTO(reportRepository.save(report));
    }

    private List<WhistleblowerReport> seedDefaultReports() {
        List<WhistleblowerReport> list = new ArrayList<>();

        list.add(WhistleblowerReport.builder()
                .caseToken("WB-7E1A-2026")
                .category("POSH_HARASSMENT")
                .incidentDate(LocalDate.now().minusDays(5))
                .description("Inappropriate remarks and hostile environment created during an off-site team dinner.")
                .priority("CRITICAL")
                .investigationStatus("EVIDENCE_COLLECTING")
                .investigationNotes("Witness statements gathered from 3 attendees. CCTV footage requested from venue.")
                .assignedOfficer("ICC Presiding Officer: Dr. Kavita Sharma")
                .createdAt(LocalDateTime.now().minusDays(4))
                .build());

        list.add(WhistleblowerReport.builder()
                .caseToken("WB-3B92-2026")
                .category("FINANCIAL_FRAUD")
                .incidentDate(LocalDate.now().minusDays(14))
                .description("Vendor invoicing irregularities observed in Singapore data center hardware purchase.")
                .priority("HIGH")
                .investigationStatus("RESOLVED")
                .investigationNotes("Audit conducted with Singapore regional entity finance leads.")
                .assignedOfficer("Internal Audit Directorate")
                .resolutionSummary("Vendor contract terminated. Overcharged credit notes amounting to $12,400 SGD recovered.")
                .createdAt(LocalDateTime.now().minusDays(12))
                .resolvedAt(LocalDateTime.now().minusDays(2))
                .build());

        return reportRepository.saveAll(list);
    }

    private ReportPublicStatusDTO toPublicDTO(WhistleblowerReport r) {
        return ReportPublicStatusDTO.builder()
                .caseToken(r.getCaseToken())
                .category(r.getCategory())
                .incidentDate(r.getIncidentDate())
                .priority(r.getPriority())
                .investigationStatus(r.getInvestigationStatus())
                .assignedOfficer(r.getAssignedOfficer())
                .resolutionSummary(r.getResolutionSummary())
                .createdAt(r.getCreatedAt())
                .resolvedAt(r.getResolvedAt())
                .build();
    }

    private ConfidentialReportItemDTO toConfidentialDTO(WhistleblowerReport r) {
        return ConfidentialReportItemDTO.builder()
                .id(r.getId())
                .caseToken(r.getCaseToken())
                .category(r.getCategory())
                .incidentDate(r.getIncidentDate())
                .description(r.getDescription())
                .priority(r.getPriority())
                .investigationStatus(r.getInvestigationStatus())
                .investigationNotes(r.getInvestigationNotes())
                .assignedOfficer(r.getAssignedOfficer())
                .resolutionSummary(r.getResolutionSummary())
                .createdAt(r.getCreatedAt())
                .resolvedAt(r.getResolvedAt())
                .build();
    }
}
