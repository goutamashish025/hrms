package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ExpenseDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExpenseClaimDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private String title;
        private String category;
        private Double amount;
        private LocalDate expenseDate;
        private String description;
        private String receiptFileName;
        private String receiptUrl;
        private String status;
        private String managerApprovalNotes;
        private String financeApprovalNotes;
        private Integer payrollMonth;
        private Integer payrollYear;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateExpenseClaimRequest {
        private String title;
        private String category;
        private Double amount;
        private LocalDate expenseDate;
        private String description;
        private String receiptFileName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApproveExpenseRequest {
        private String notes;
        private Integer payrollMonth;
        private Integer payrollYear;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RejectExpenseRequest {
        private String reason;
    }
}
