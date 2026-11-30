package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrgChartDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrgNodeDTO {
        private Long id;
        private String employeeCode;
        private String fullName;
        private String designation;
        private String department;
        private String email;
        private String avatarUrl;
        private String role;
        private Double salary;
        private int directReportCount;
        @Builder.Default
        private List<OrgNodeDTO> children = new ArrayList<>();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SpanOfControlDTO {
        private int totalEmployees;
        private int totalManagers;
        private double averageSpanOfControl;
        private int maxDirectReports;
        private int hierarchyDepth;
        private int orphanedCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransferManagerRequest {
        private Long employeeId;
        private Long newManagerId;
        private String newDepartment;
        private LocalDate effectiveDate;
        private String reason;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TransferAuditDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String previousManagerName;
        private String newManagerName;
        private String previousDepartment;
        private String newDepartment;
        private LocalDate effectiveDate;
        private String reason;
        private String transferredByName;
        private String createdAt;
    }
}
