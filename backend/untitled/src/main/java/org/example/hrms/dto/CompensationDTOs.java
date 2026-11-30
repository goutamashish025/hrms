package org.example.hrms.dto;

import lombok.*;
import java.util.List;

public class CompensationDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SalaryGradeDTO {
        private Long id;
        private String gradeCode;
        private String gradeName;
        private Double minSalary;
        private Double midSalary;
        private Double maxSalary;
        private Double experienceYearsMin;
        private Double experienceYearsMax;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CompaRatioEmployeeDTO {
        private Long employeeId;
        private String fullName;
        private String employeeCode;
        private String department;
        private String designation;
        private Double salary;
        private String gradeCode;
        private String gradeName;
        private Double gradeMidpoint;
        private Double compaRatio;
        private String equityStatus; // UNDERPAID_CRITICAL, BALANCED, OVERPAID
        private String appraisalBand;
        private Double appraisalScore;
        private Double recommendedAdjustment;
        private String flightRiskLevel; // HIGH, MEDIUM, LOW
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MeritCycleDTO {
        private String department;
        private int eligibleEmployees;
        private Double totalCurrentSalary;
        private Double allocatedPoolPercentage; // e.g. 8.5%
        private Double poolBudgetAmount;
        private Double plannedHikesTotal;
        private Double remainingBudget;
        private List<CompaRatioEmployeeDTO> employees;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AllocateHikeRequest {
        private Long employeeId;
        private Double hikePercentage;
        private String justification;
    }
}
