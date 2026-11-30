package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LetterDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GenerateLetterRequest {
        private Long employeeId;
        private String letterType; // PROMOTION, COMPENSATION_HIKE, TRANSFER, EXPERIENCE
        private String revisedDesignation;
        private Double revisedSalary;
        private String newDepartment;
        private LocalDate effectiveDate;
        private String notes;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OfficialLetterDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private String referenceNumber;
        private String letterType;
        private String subject;
        private String bodyHtml;
        private String revisedDesignation;
        private Double revisedSalary;
        private String verificationHash;
        private String issuedByName;
        private LocalDateTime issuedAt;
    }
}
