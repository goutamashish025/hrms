package org.example.hrms.dto;

import lombok.*;
import java.util.List;

public class CopilotDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CopilotQueryRequest {
        private String query;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CopilotQueryResponse {
        private String answer;
        private String intent; // ATTRITION_RISK, COMPA_RATIO, HEADCOUNT, DRAFT_LETTER, GENERAL
        private String primaryAction;
        private String actionUrl;
        private List<String> suggestions;
        private List<CopilotRiskItem> riskItems;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CopilotRiskItem {
        private String employeeName;
        private String employeeCode;
        private String department;
        private String designation;
        private Double compaRatio;
        private String performanceBand;
        private String riskReason;
        private String suggestedRemedy;
    }
}
