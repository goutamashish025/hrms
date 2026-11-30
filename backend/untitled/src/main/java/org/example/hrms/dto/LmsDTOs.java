package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LmsDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CourseDTO {
        private Long id;
        private String title;
        private String category;
        private String description;
        private Integer durationMinutes;
        private boolean mandatory;
        private String targetDepartment;
        private String thumbnailUrl;
        private String syllabus;
        private String instructorName;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EnrollmentDTO {
        private Long id;
        private Long courseId;
        private String courseTitle;
        private String category;
        private Integer durationMinutes;
        private boolean mandatory;
        private String instructorName;
        private Long employeeId;
        private String employeeName;
        private String status;
        private Integer progressPercentage;
        private LocalDate deadline;
        private Integer score;
        private String certificateId;
        private LocalDateTime enrolledAt;
        private LocalDateTime completedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateCourseRequest {
        private String title;
        private String category;
        private String description;
        private Integer durationMinutes;
        private boolean mandatory;
        private String targetDepartment;
        private String syllabus;
        private String instructorName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignCourseRequest {
        private Long courseId;
        private Long employeeId;
        private LocalDate deadline;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateProgressRequest {
        private Integer progressPercentage;
        private Integer score;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LmsStatsDTO {
        private long totalCourses;
        private long totalEnrollments;
        private long completedCount;
        private long inProgressCount;
        private double overallCompletionRate;
    }
}
