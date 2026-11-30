package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_candidates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCandidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_opening_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JobOpening jobOpening;

    @Column(nullable = false)
    private String candidateName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    private String currentCompany;

    @Builder.Default
    private Double experienceYears = 3.5;

    private String resumeUrl;

    @Column(length = 30)
    @Builder.Default
    private String source = "LINKEDIN"; // LINKEDIN, REFERRAL, CAREER_PORTAL, DIRECT

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String stage = "APPLIED"; // APPLIED, SCREENING, TECH_ROUND_1, TECH_ROUND_2, HR_ROUND, OFFERED, HIRED, REJECTED

    @Builder.Default
    private int rating = 4; // 1 to 5 stars

    @Column(columnDefinition = "TEXT")
    private String notes; // Interview score & technical evaluation

    private Double offeredCtc;

    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
}
