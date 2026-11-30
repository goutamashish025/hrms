package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "employee_goals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Goal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User employee;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String category = "INDIVIDUAL"; // INDIVIDUAL, TEAM, COMPANY_OKR

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String quarter = "Q4-2026"; // Q1, Q2, Q3, Q4

    @Builder.Default
    private int progressPercentage = 0; // 0 to 100

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "IN_PROGRESS"; // NOT_STARTED, IN_PROGRESS, COMPLETED, BLOCKED

    private LocalDate dueDate;

    @Column(columnDefinition = "TEXT")
    private String managerFeedback;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
