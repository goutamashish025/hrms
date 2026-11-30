package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PerformanceDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GoalDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private String title;
        private String description;
        private String category;
        private String quarter;
        private int progressPercentage;
        private String status;
        private LocalDate dueDate;
        private String managerFeedback;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateGoalRequest {
        private String title;
        private String description;
        private String category;
        private String quarter;
        private int progressPercentage;
        private LocalDate dueDate;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateGoalProgressRequest {
        private int progressPercentage;
        private String status;
        private String managerFeedback;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AppraisalReviewDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private String designation;
        private Long reviewerId;
        private String reviewerName;
        private int cycleYear;
        private String cycleType;
        private Double selfRating;
        private String selfComments;
        private Double managerRating;
        private String managerFeedback;
        private Double technicalScore;
        private Double deliveryScore;
        private Double leadershipScore;
        private Double finalScore;
        private String performanceBand;
        private Double recommendedHikePercentage;
        private boolean promotionRecommended;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime completedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitSelfReviewRequest {
        private Double selfRating;
        private String selfComments;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ManagerAppraisalEvaluationRequest {
        private Double managerRating;
        private String managerFeedback;
        private Double technicalScore;
        private Double deliveryScore;
        private Double leadershipScore;
        private Double recommendedHikePercentage;
        private boolean promotionRecommended;
        private String performanceBand;
    }
}
