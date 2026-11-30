package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class FinanceDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GiveSalaryRaiseRequest {
        private Long employeeId;
        private Double revisedSalary;
        private LocalDate effectiveDate; // e.g. 2026-10-01
        private String revisedDesignation;
        private String reason; // e.g. "Annual Merit Hike", "Promotion"
        private Boolean generateLetter;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SalaryIncrementDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private Double previousSalary;
        private Double revisedSalary;
        private Double hikeAmount;
        private Double hikePercentage;
        private LocalDate effectiveDate;
        private int effectiveMonth;
        private int effectiveYear;
        private String reason;
        private String revisedDesignation;
        private String letterReference;
        private String approvedByName;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EarningsBreakdownDTO {
        private Double basic;
        private Double hra;
        private Double special;
        private Double conveyance;
        private Double gross;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DeductionsBreakdownDTO {
        private Double pf;
        private Double professionalTax;
        private Double taxDeduction;
        private Double totalDeductions;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AnnualTaxProjectionDTO {
        private Double annualGross;
        private Double standardDeduction;
        private Double section80cPf;
        private Double taxableIncome;
        private Double projectedAnnualTax;
        private Double projectedAnnualTakeHome;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MyFinanceSummaryDTO {
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private String designation;
        private Double monthlyGrossSalary;
        private Double monthlyNetTakeHome;
        private Double annualCtc;
        private Double annualTakeHome;
        private EarningsBreakdownDTO earnings;
        private DeductionsBreakdownDTO deductions;
        private AnnualTaxProjectionDTO taxProjection;
        private SalaryIncrementDTO latestHike;
        private List<SalaryIncrementDTO> allIncrements;
        private List<PayrollDTOs.PayrollResponseDTO> recentPayslips;
        private List<LetterDTOs.OfficialLetterDTO> officialLetters;
    }
}
