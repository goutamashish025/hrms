package org.example.hrms.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "payroll_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "salary_month", "salary_year"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password", "teamMembers"})
    private User employee;

    @Column(name = "salary_month", nullable = false)
    private int month; // 1 - 12

    @Column(name = "salary_year", nullable = false)
    private int year; // e.g. 2026

    private LocalDate paymentDate;

    // --- EARNINGS ---
    private Double basicPay;
    private Double hra;
    private Double specialAllowance;
    private Double conveyanceAllowance;
    private Double grossSalary;

    // --- DEDUCTIONS ---
    private Double pfDeduction;
    private Double professionalTax;
    private Double taxDeduction; // TDS
    private int lossOfPayDays;
    private Double lossOfPayAmount;
    private Double totalDeductions;

    // --- NET DISBURSED ---
    private Double netSalary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayrollStatus status; // DRAFT, PROCESSED, PAID

    private LocalDateTime processedAt;

    private String notes;
}
