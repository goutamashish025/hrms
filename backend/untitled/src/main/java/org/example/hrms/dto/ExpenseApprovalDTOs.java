package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpenseApprovalDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcessApprovalRequestDTO {
        private String action; // APPROVE or REJECT
        private String notes;
        private String approvalRole; // MANAGER or FINANCE
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchReimburseRequestDTO {
        private Integer payrollMonth;
        private Integer payrollYear;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MultiTierExpenseItemDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private String title;
        private String category;
        private Double grossAmount;
        private Double gstAmount;
        private Double netAmount;
        private LocalDate expenseDate;
        private String description;
        private String receiptFileName;
        private String status; // PENDING_MANAGER, PENDING_FINANCE, APPROVED, REJECTED, DISBURSED
        private String currentApprovalStage; // "Stage 1: Line Manager" or "Stage 2: Finance Director"
        private String managerNotes;
        private String financeNotes;
        private Integer payrollMonth;
        private Integer payrollYear;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExpenseSummaryStatsDTO {
        private Double totalPendingManager;
        private Double totalPendingFinance;
        private Double totalApprovedForPayroll;
        private Double totalDisbursedYtd;
        private int pendingCount;
    }
}
