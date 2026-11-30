package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "salary_increments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalaryIncrement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User employee;

    @Column(nullable = false)
    private Double previousSalary;

    @Column(nullable = false)
    private Double revisedSalary;

    private Double hikeAmount;

    private Double hikePercentage;

    @Column(nullable = false)
    private LocalDate effectiveDate; // e.g. 2026-10-01

    @Column(nullable = false)
    private int effectiveMonth; // e.g. 10 for October

    @Column(nullable = false)
    private int effectiveYear; // e.g. 2026

    private String reason; // e.g. "Annual Merit Review", "Promotion to Lead"

    private String revisedDesignation;

    private String letterReference; // e.g. HR/2026/COMP-842

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User approvedBy;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.hikeAmount == null && this.previousSalary != null && this.revisedSalary != null) {
            this.hikeAmount = this.revisedSalary - this.previousSalary;
        }
        if (this.hikePercentage == null && this.previousSalary != null && this.previousSalary > 0 && this.hikeAmount != null) {
            this.hikePercentage = Math.round((this.hikeAmount / this.previousSalary) * 1000.0) / 10.0;
        }
        if (this.effectiveDate != null) {
            this.effectiveMonth = this.effectiveDate.getMonthValue();
            this.effectiveYear = this.effectiveDate.getYear();
        }
    }
}
