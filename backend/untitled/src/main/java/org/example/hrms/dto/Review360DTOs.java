package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class Review360DTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitFeedbackDTO {
        private Long reviewId;
        private Double technicalScore;
        private Double communicationScore;
        private Double leadershipScore;
        private Double executionScore;
        private String strengths;
        private String areasForGrowth;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InitiateCycleDTO {
        private String reviewCycle;
        private Long revieweeId;
        private List<Long> peerReviewerIds;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Review360ItemDTO {
        private Long id;
        private String reviewCycle;
        private Long revieweeId;
        private String revieweeName;
        private String revieweeCode;
        private String revieweeDepartment;
        private String revieweeDesignation;

        private Long reviewerId;
        private String reviewerName;
        private String reviewerCode;
        private String reviewerType;

        private Double technicalScore;
        private Double communicationScore;
        private Double leadershipScore;
        private Double executionScore;
        private Double overallScore;

        private String strengths;
        private String areasForGrowth;
        private String aiConsensusFeedback;
        private String status;
        private LocalDateTime submittedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CompetencyRadarSummaryDTO {
        private String employeeName;
        private String reviewCycle;
        private Double avgTechnical;
        private Double avgCommunication;
        private Double avgLeadership;
        private Double avgExecution;
        private Double aggregateScore;
        private int totalReviewsReceived;
        private List<String> topStrengths;
        private List<String> growthThemes;
        private String executiveAiSummary;
    }
}
