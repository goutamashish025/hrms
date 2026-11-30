package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDateTime;

public class AtsPipelineDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScheduleInterviewRequestDTO {
        private Long candidateId;
        private Long openingId;
        private String stage;
        private Long interviewerId;
        private LocalDateTime scheduledAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmitScorecardRequestDTO {
        private Long interviewId;
        private Double technicalScore;
        private Double problemSolvingScore;
        private Double communicationScore;
        private String recommendation; // STRONG_HIRE, HIRE, WEAK_HIRE, NO_HIRE
        private String interviewerFeedback;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PipelineCandidateDTO {
        private Long interviewId;
        private Long candidateId;
        private String candidateName;
        private String candidateEmail;
        private String candidatePhone;
        private Long openingId;
        private String openingTitle;
        private String department;
        private String stage; // PHONE_SCREEN, TECH_ROUND_1, SYSTEM_DESIGN, LEADERSHIP_FIT, OFFER_STAGE
        private Integer matchScore;
        private String interviewerName;
        private LocalDateTime scheduledAt;
        private String status;
        private Double overallScore;
        private String recommendation;
        private String interviewerFeedback;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PipelineSummaryDTO {
        private int phoneScreenCount;
        private int techRound1Count;
        private int systemDesignCount;
        private int leadershipFitCount;
        private int offerStageCount;
        private int totalInPipeline;
    }
}
