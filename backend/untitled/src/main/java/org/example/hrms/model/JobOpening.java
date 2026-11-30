package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "job_openings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobOpening {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String jobCode; // e.g. JOB-2026-001

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 60)
    private String department;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String employmentType = "FULL_TIME"; // FULL_TIME, CONTRACT, INTERNSHIP

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String experienceLevel = "MID_SENIOR"; // ENTRY, MID_SENIOR, LEAD, DIRECTOR

    @Builder.Default
    private int openPositions = 1;

    private Double minSalary;
    private Double maxSalary;

    @Column(length = 100)
    @Builder.Default
    private String location = "Bengaluru, Hybrid";

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ACTIVE"; // DRAFT, ACTIVE, ON_HOLD, CLOSED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hiring_manager_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User hiringManager;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
