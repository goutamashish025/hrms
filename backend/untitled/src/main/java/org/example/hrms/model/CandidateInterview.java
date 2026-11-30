package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidate_interviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateInterview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "candidate_id", nullable = false)
    private JobCandidate candidate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "opening_id", nullable = false)
    private JobOpening jobOpening;

    @Column(nullable = false)
    private String stage; // PHONE_SCREEN, TECH_ROUND_1, SYSTEM_DESIGN, LEADERSHIP_FIT, OFFER_STAGE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interviewer_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User interviewer;

    private LocalDateTime scheduledAt;

    @Column(nullable = false)
    private String status; // SCHEDULED, COMPLETED, CANCELLED

    private Integer matchScore; // e.g. 92%

    private Double technicalScore; // 1-5

    private Double problemSolvingScore; // 1-5

    private Double communicationScore; // 1-5

    private String recommendation; // STRONG_HIRE, HIRE, WEAK_HIRE, NO_HIRE

    @Column(columnDefinition = "TEXT")
    private String interviewerFeedback;

    private LocalDateTime completedAt;

    @PrePersist
    public void prePersist() {
        if (status == null) status = "SCHEDULED";
        if (matchScore == null) matchScore = 85;
    }
}
