package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "performance_reviews_360")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReview360 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String reviewCycle; // e.g. "Q4 2026 Enterprise 360"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User reviewee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User reviewer;

    @Column(nullable = false)
    private String reviewerType; // SELF, MANAGER, PEER, DIRECT_REPORT

    private Double technicalScore; // 1.0 - 5.0

    private Double communicationScore; // 1.0 - 5.0

    private Double leadershipScore; // 1.0 - 5.0

    private Double executionScore; // 1.0 - 5.0

    private Double overallScore;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String areasForGrowth;

    @Column(columnDefinition = "TEXT")
    private String aiConsensusFeedback;

    @Column(nullable = false)
    private String status; // PENDING, SUBMITTED

    private LocalDateTime submittedAt;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status == null) status = "PENDING";
    }
}
