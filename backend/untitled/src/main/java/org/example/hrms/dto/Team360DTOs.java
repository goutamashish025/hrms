package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Team360DTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TeamMemberCardDTO {
        private Long id;
        private String employeeCode;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String designation;
        private String department;
        private LocalDate dateOfJoining;
        private Boolean active;

        // Today's Real-time Availability
        private String todayStatus; // "IN_OFFICE", "WORK_FROM_HOME", "ON_LEAVE", "NOT_CHECKED_IN"
        private LocalTime checkInTime;
        private LocalTime checkOutTime;
        private Double hoursWorkedToday;

        // Balances
        private Double casualLeaveRemaining;
        private Double sickLeaveRemaining;
        private Double paidLeaveRemaining;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TeamAttendanceLogDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String department;
        private LocalDate date;
        private LocalTime checkIn;
        private LocalTime checkOut;
        private String status;
        private Double hoursWorked;
        private Boolean withinGeofence;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TeamLeaveRecordDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private String leaveType;
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer days;
        private String reason;
        private String status;
        private LocalDate appliedAt;
        private String managerRemarks;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TeamWfhRecordDTO {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String employeeCode;
        private LocalDate date;
        private String reason;
        private String status;
        private LocalDate appliedAt;
        private String managerRemarks;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TeamHubOverviewDTO {
        private int totalMembers;
        private int presentToday;
        private int wfhToday;
        private int onLeaveToday;
        private int notCheckedInToday;
        private int pendingLeaveRequests;
        private int pendingWfhRequests;
        private String managerName;
        private String managerDepartment;
        private List<TeamMemberCardDTO> members;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActionApprovalRequestDTO {
        private String action; // "APPROVE" or "REJECT"
        private String remarks;
    }
}
