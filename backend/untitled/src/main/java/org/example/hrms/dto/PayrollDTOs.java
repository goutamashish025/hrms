package org.example.hrms.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import org.example.hrms.model.PayrollStatus;

import java.time.LocalDate;
import java.util.List;

public class PayrollDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PayrollSummaryDTO {
        private int month;
        private int year;
        private String monthLabel;
        private long totalEmployees;
        private Double totalGrossSalary;
        private Double totalDeductions;
        private Double totalNetDisbursed;

        @JsonProperty("isProcessed")
        private boolean isProcessed;

        @JsonProperty("isAllPaid")
        private boolean isAllPaid;

        private List<PayrollResponseDTO> records;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PayrollResponseDTO {
        private Long id;
        private Long employeeId;
        private String employeeCode;
        private String employeeName;
        private String email;
        private String designation;
        private String department;

        private int month;
        private int year;
        private String monthLabel;
        private LocalDate paymentDate;

        // Earnings
        private Double basicPay;
        private Double hra;
        private Double specialAllowance;
        private Double conveyanceAllowance;
        private Double grossSalary;

        // Deductions
        private Double pfDeduction;
        private Double professionalTax;
        private int lossOfPayDays;
        private Double lossOfPayAmount;
        private Double totalDeductions;

        // Net
        private Double netSalary;
        private PayrollStatus status;
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcessPayrollRequest {
        private int month;
        private int year;
        private String notes;
    }
}
