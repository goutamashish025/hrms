package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "appraisal_reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppraisalReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User reviewer;

    @Column(nullable = false)
    private int cycleYear; // e.g. 2026

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String cycleType = "ANNUAL"; // ANNUAL, MID_YEAR

    private Double selfRating; // 1.0 to 5.0

    @Column(columnDefinition = "TEXT")
    private String selfComments;

    private Double managerRating; // 1.0 to 5.0

    @Column(columnDefinition = "TEXT")
    private String managerFeedback;

    @Builder.Default
    private Double technicalScore = 4.0;

    @Builder.Default
    private Double deliveryScore = 4.0;

    @Builder.Default
    private Double leadershipScore = 4.0;

    private Double finalScore; // Calibrated final score

    @Column(length = 50)
    private String performanceBand; // EXCEEDS_EXPECTATIONS, MEETS_EXPECTATIONS, NEEDS_IMPROVEMENT

    private Double recommendedHikePercentage; // e.g. 12.5%

    @Builder.Default
    private boolean promotionRecommended = false;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "SELF_REVIEW_PENDING"; // SELF_REVIEW_PENDING, MANAGER_REVIEW_PENDING, HR_CALIBRATION, COMPLETED

    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
