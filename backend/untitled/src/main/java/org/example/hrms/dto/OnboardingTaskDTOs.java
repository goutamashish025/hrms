package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class OnboardingTaskDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToggleTaskDTO {
        private Boolean completed;
        private String verifiedBy;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OnboardingTaskItemDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String category;
        private String title;
        private String description;
        private String assignedRole;
        private Integer dueDayOffset;
        private Boolean completed;
        private LocalDateTime completedAt;
        private String verifiedBy;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeOnboardingProgressDTO {
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String designation;
        private String department;
        private int totalTasks;
        private int completedTasks;
        private int completionPercentage;
        private List<OnboardingTaskItemDTO> tasks;
    }
}
