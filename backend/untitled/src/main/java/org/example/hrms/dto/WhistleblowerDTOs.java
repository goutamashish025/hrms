package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class WhistleblowerDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileReportRequestDTO {
        private String category; // POSH_HARASSMENT, FINANCIAL_FRAUD, DISCRIMINATION, WORKPLACE_SAFETY, ETHICS_VIOLATION
        private LocalDate incidentDate;
        private String description;
        private String priority;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateInvestigationRequestDTO {
        private String status; // UNDER_INVESTIGATION, EVIDENCE_COLLECTING, RESOLVED, DISMISSED
        private String notes;
        private String resolutionSummary;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReportPublicStatusDTO {
        private String caseToken;
        private String category;
        private LocalDate incidentDate;
        private String priority;
        private String investigationStatus;
        private String assignedOfficer;
        private String resolutionSummary;
        private LocalDateTime createdAt;
        private LocalDateTime resolvedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ConfidentialReportItemDTO {
        private Long id;
        private String caseToken;
        private String category;
        private LocalDate incidentDate;
        private String description;
        private String priority;
        private String investigationStatus;
        private String investigationNotes;
        private String assignedOfficer;
        private String resolutionSummary;
        private LocalDateTime createdAt;
        private LocalDateTime resolvedAt;
    }
}
