package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class EngagementDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PulseSurveyDTO {
        private Long id;
        private String title;
        private String question;
        private String category;
        private boolean active;
        private int responseCount;
        private Double averageScore;
        private LocalDateTime expiresAt;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitSurveyRequest {
        private Long surveyId;
        private Integer rating; // 1 to 10
        private String comment;
        private String department;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EnpsAnalyticsDTO {
        private int totalResponses;
        private int promotersCount; // 9-10
        private int passivesCount;  // 7-8
        private int detractorsCount; // 1-6
        private double promoterPercentage;
        private double detractorPercentage;
        private int enpsScore; // -100 to +100
        private String sentimentVerdict; // EXCELLENT, HEALTHY, NEEDS_ATTENTION, CRITICAL
        private List<DepartmentSentimentDTO> departmentBreakdown;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentSentimentDTO {
        private String department;
        private double averageRating;
        private int responseCount;
        private int departmentEnps;
    }
}
