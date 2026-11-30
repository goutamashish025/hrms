package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "onboarding_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User employee;

    @Column(nullable = false)
    private String category; // DOCUMENTATION, IT_HARDWARE, ACCESS_SECURITY, TRAINING_COMPLIANCE, TEAM_SYNC

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String assignedRole; // EMPLOYEE, IT_ADMIN, HR_MANAGER, MANAGER

    private Integer dueDayOffset; // 1, 3, 7, 14, 30

    private Boolean completed;

    private LocalDateTime completedAt;

    private String verifiedBy;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (completed == null) completed = false;
        if (dueDayOffset == null) dueDayOffset = 1;
    }
}
