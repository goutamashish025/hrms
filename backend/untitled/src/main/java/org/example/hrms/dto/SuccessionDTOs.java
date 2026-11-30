package org.example.hrms.dto;

import lombok.*;
import java.util.List;

public class SuccessionDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SuccessionPlanDTO {
        private Long id;
        private String criticalRoleTitle;
        private String department;
        private Long incumbentId;
        private String incumbentName;
        private String incumbentCode;
        private String benchStrength; // STRONG, MODERATE, CRITICAL_RISK
        private Double vacancyImpactScore;
        private String emergencyInterimPlan;
        private List<SuccessorCandidateDTO> successors;
        private String createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SuccessorCandidateDTO {
        private Long id;
        private Long candidateId;
        private String candidateName;
        private String candidateCode;
        private String candidateDepartment;
        private String currentDesignation;
        private String readinessLevel; // READY_NOW, READY_1_YEAR, READY_2_YEARS
        private String performanceRating;
        private String flightRisk;
        private String developmentNeeds;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateSuccessionPlanRequest {
        private String criticalRoleTitle;
        private String department;
        private Long incumbentId;
        private Double vacancyImpactScore;
        private String emergencyInterimPlan;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddSuccessorRequest {
        private Long planId;
        private Long candidateId;
        private String readinessLevel;
        private String developmentNeeds;
    }
}
