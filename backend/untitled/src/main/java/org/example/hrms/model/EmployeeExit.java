package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee_exits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeExit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User employee;

    @Column(nullable = false)
    private LocalDate resignationDate;

    @Column(nullable = false)
    private LocalDate proposedLastWorkingDay;

    private LocalDate officialLastWorkingDay;

    @Builder.Default
    private int noticePeriodDays = 30;

    @Column(nullable = false, length = 100)
    private String reason; // Better Opportunity, Relocation, Higher Studies, Personal, Health, Career Break

    @Column(columnDefinition = "TEXT")
    private String feedback; // Exit interview comments & feedback

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "SUBMITTED"; // SUBMITTED, IN_NOTICE, CLEARANCE_PENDING, RELIEVED, REJECTED, WITHDRAWN

    // --- Department NOC Clearances ---
    @Builder.Default
    private boolean managerClearance = false;
    private String managerClearanceNotes;

    @Builder.Default
    private boolean itClearance = false;
    private String itClearanceNotes;

    @Builder.Default
    private boolean financeClearance = false;
    private String financeClearanceNotes;

    @Builder.Default
    private boolean hrClearance = false;
    private String hrClearanceNotes;

    private Double finalSettlementAmount; // Full and Final (FnF) amount

    @Builder.Default
    private boolean relievingLetterIssued = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User approvedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime relievedAt;
}
