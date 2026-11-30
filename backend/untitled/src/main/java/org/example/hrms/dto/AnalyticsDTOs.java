package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AnalyticsDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExecutiveDashboardDTO {
        private long totalHeadcount;
        private long activeStaff;
        private long separatedStaff;
        private double monthlyPayrollDisbursed;
        private double averageSalary;
        private long openJobRequisitions;
        private long candidatesInPipeline;
        private double retentionRatePercentage;
        private List<DepartmentAnalyticsDTO> departmentBreakdown;
        private AttritionAnalyticsDTO attritionAnalytics;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentAnalyticsDTO {
        private String department;
        private long headcount;
        private double totalSalary;
        private double averageSalary;
        private double workforcePercentage;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AttritionAnalyticsDTO {
        private double turnoverRatePercentage;
        private long totalExits;
        private double averageNoticePeriodDays;
        private List<ReasonCountDTO> topExitReasons;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReasonCountDTO {
        private String reason;
        private long count;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatutoryReportDTO {
        private int month;
        private int year;
        private int coveredEmployeesCount;
        private double totalGrossSalary;
        private double totalEmployeePf;
        private double totalEmployerPf;
        private double totalProfessionalTax;
        private double totalTds;
        private double totalComplianceRemittance;
        private List<StatutoryRowDTO> records;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatutoryRowDTO {
        private String employeeCode;
        private String employeeName;
        private String department;
        private double grossSalary;
        private double basicPay;
        private double pfDeduction;
        private double employerPf;
        private double professionalTax;
        private double tdsDeduction;
        private double netDisbursed;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AnnouncementDTO {
        private Long id;
        private String title;
        private String content;
        private String category;
        private String priority;
        private String targetDepartment;
        private String authorName;
        private boolean pinned;
        private LocalDateTime publishedAt;
        private LocalDate expiresAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateAnnouncementRequest {
        private String title;
        private String content;
        private String category;
        private String priority;
        private String targetDepartment;
        private boolean pinned;
        private LocalDate expiresAt;
    }
}
