package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "comp_off_grants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompOffGrant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers", "manager"})
    private User employee;

    @Column(nullable = false)
    private LocalDate workedDate;

    @Column(nullable = false)
    @Builder.Default
    private Double compOffDays = 1.0; // 1.0 or 0.5

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers", "manager"})
    private User approvedBy;

    private String managerNotes;

    private LocalDateTime appliedAt;

    private LocalDateTime processedAt;

    @PrePersist
    public void prePersist() {
        if (this.appliedAt == null) {
            this.appliedAt = LocalDateTime.now();
        }
    }
}
