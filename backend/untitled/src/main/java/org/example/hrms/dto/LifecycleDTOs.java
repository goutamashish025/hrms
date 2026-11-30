package org.example.hrms.dto;

import lombok.*;
import org.example.hrms.enums.Role;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LifecycleDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OnboardEmployeeRequest {
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private LocalDate dateOfBirth;
        private LocalDate dateOfJoining;
        private String department;
        private String designation;
        private Role role; // EMPLOYEE, MANAGER, HR_MANAGER, ADMIN
        private Long managerId;
        private Double salary;
        private Long shiftId; // optional, defaults to General Shift (GEN)
        private String password; // optional, defaults to Admin@123
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResignationRequest {
        private LocalDate proposedLastWorkingDay;
        private int noticePeriodDays;
        private String reason;
        private String feedback;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClearanceUpdateRequest {
        private String departmentType; // MANAGER, IT, FINANCE, HR
        private boolean cleared;
        private String notes;
        private Double finalSettlementAmount; // optional for finance
        private LocalDate officialLastWorkingDay; // optional for HR
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeExitDTO {
        private Long id;
        private Long employeeId;
        private String employeeCode;
        private String employeeName;
        private String employeeEmail;
        private String department;
        private String designation;
        private LocalDate dateOfJoining;
        private LocalDate resignationDate;
        private LocalDate proposedLastWorkingDay;
        private LocalDate officialLastWorkingDay;
        private int noticePeriodDays;
        private String reason;
        private String feedback;
        private String status;

        private boolean managerClearance;
        private String managerClearanceNotes;

        private boolean itClearance;
        private String itClearanceNotes;

        private boolean financeClearance;
        private String financeClearanceNotes;

        private boolean hrClearance;
        private String hrClearanceNotes;

        private Double finalSettlementAmount;
        private boolean relievingLetterIssued;

        private String approvedByName;
        private LocalDateTime createdAt;
        private LocalDateTime relievedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RelievingLetterDTO {
        private String letterNumber;
        private String employeeName;
        private String employeeCode;
        private String designation;
        private String department;
        private LocalDate dateOfJoining;
        private LocalDate dateOfRelieving;
        private String reason;
        private String authorizedSignatory;
        private String companyName;
        private LocalDate issueDate;
    }
}
