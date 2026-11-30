package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDateTime;

public class RecruitmentDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class JobOpeningDTO {
        private Long id;
        private String jobCode;
        private String title;
        private String department;
        private String employmentType;
        private String experienceLevel;
        private int openPositions;
        private Double minSalary;
        private Double maxSalary;
        private String location;
        private String description;
        private String requirements;
        private String status;
        private Long hiringManagerId;
        private String hiringManagerName;
        private int candidateCount;
        private LocalDateTime createdAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateJobOpeningRequest {
        private String title;
        private String department;
        private String employmentType;
        private String experienceLevel;
        private int openPositions;
        private Double minSalary;
        private Double maxSalary;
        private String location;
        private String description;
        private String requirements;
        private Long hiringManagerId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CandidateDTO {
        private Long id;
        private Long jobOpeningId;
        private String jobTitle;
        private String jobDepartment;
        private String candidateName;
        private String email;
        private String phone;
        private String currentCompany;
        private Double experienceYears;
        private String resumeUrl;
        private String source;
        private String stage;
        private int rating;
        private String notes;
        private Double offeredCtc;
        private LocalDateTime appliedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateCandidateRequest {
        private Long jobOpeningId;
        private String candidateName;
        private String email;
        private String phone;
        private String currentCompany;
        private Double experienceYears;
        private String source;
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateCandidateStageRequest {
        private String stage; // APPLIED, SCREENING, TECH_ROUND_1, TECH_ROUND_2, HR_ROUND, OFFERED, HIRED, REJECTED
        private int rating;
        private String notes;
        private Double offeredCtc;
    }
}
