package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "whistleblower_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhistleblowerReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String caseToken; // Secret access token, e.g. "WB-9821-2026"

    @Column(nullable = false)
    private String category; // POSH_HARASSMENT, FINANCIAL_FRAUD, DISCRIMINATION, WORKPLACE_SAFETY, ETHICS_VIOLATION

    @Column(nullable = false)
    private LocalDate incidentDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String priority; // CRITICAL, HIGH, MEDIUM

    @Column(nullable = false)
    private String investigationStatus; // UNDER_INVESTIGATION, EVIDENCE_COLLECTING, RESOLVED, DISMISSED

    @Column(columnDefinition = "TEXT")
    private String investigationNotes;

    private String assignedOfficer; // "Internal Complaints Committee"

    @Column(columnDefinition = "TEXT")
    private String resolutionSummary;

    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (investigationStatus == null) investigationStatus = "UNDER_INVESTIGATION";
        if (assignedOfficer == null) assignedOfficer = "Internal Complaints Committee (ICC)";
        if (priority == null) priority = "HIGH";
    }
}
