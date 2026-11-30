package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "income_tax_declarations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"employee_id", "financial_year"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncomeTaxDeclaration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers", "manager"})
    private User employee;

    @Column(name = "financial_year", nullable = false, length = 12)
    @Builder.Default
    private String financialYear = "2026-2027";

    @Column(nullable = false, length = 10)
    @Builder.Default
    private String selectedRegime = "NEW"; // "NEW" or "OLD"

    private Double grossAnnualSalary;

    // SECTION 80C (Max 1,50,000)
    @Builder.Default
    private Double section80c = 0.0;

    // SECTION 80D (Health Insurance - Max 50,000)
    @Builder.Default
    private Double section80d = 0.0;

    // HRA RENT PAID & LANDLORD PAN
    @Builder.Default
    private Double hraAnnualRentPaid = 0.0;

    private String landlordPan;

    // SECTION 24(b) - Home Loan Interest (Max 2,00,000)
    @Builder.Default
    private Double homeLoanInterest24b = 0.0;

    // SECTION 80CCD(1B) - NPS Additional (Max 50,000)
    @Builder.Default
    private Double nps80ccd1b = 0.0;

    // SUMMARY METRICS
    private Double totalOldDeductions;
    private Double taxableIncomeOld;
    private Double taxableIncomeNew;
    private Double taxPayableOld;
    private Double taxPayableNew;
    private Double taxSavings;
    private String recommendedRegime;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String submissionStatus = "DRAFT"; // "DRAFT" or "SUBMITTED"

    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    public void prePersist() {
        this.updatedAt = LocalDateTime.now();
    }
}
