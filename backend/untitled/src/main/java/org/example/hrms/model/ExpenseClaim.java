package org.example.hrms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expense_claims")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private User employee;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category; // TRAVEL, MEALS, BROADBAND, EQUIPMENT, MEDICAL, OTHER

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private LocalDate expenseDate;

    @Column(length = 1000)
    private String description;

    private String receiptFileName;

    @Column(length = 500)
    private String receiptUrl;

    @Column(nullable = false)
    private String status; // PENDING_MANAGER, PENDING_FINANCE, APPROVED, REJECTED, DISBURSED

    private String managerApprovalNotes;

    private String financeApprovalNotes;

    private Integer payrollMonth;

    private Integer payrollYear;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = "PENDING_MANAGER";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
