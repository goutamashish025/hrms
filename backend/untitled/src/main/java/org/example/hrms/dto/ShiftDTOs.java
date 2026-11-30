package org.example.hrms.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ShiftDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShiftDTO {
        private Long id;
        private String name;
        private String shiftCode;
        private LocalTime startTime;
        private LocalTime endTime;
        private int graceTimeMinutes;
        private boolean nightShift;
        private String color;
        private String description;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignShiftRequest {
        private Long employeeId;
        private Long shiftId;
        private LocalDate assignedDate;
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BulkShiftAssignRequest {
        private String department;
        private Long shiftId;
        private LocalDate startDate;
        private LocalDate endDate;
        private List<Long> employeeIds; // optional: if null/empty, applies to all department members
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RosterEntryDTO {
        private Long id;
        private Long employeeId;
        private String employeeCode;
        private String employeeName;
        private String department;
        private Long shiftId;
        private String shiftName;
        private String shiftCode;
        private LocalTime startTime;
        private LocalTime endTime;
        private String color;
        private boolean nightShift;
        private LocalDate assignedDate;
        private String notes;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeRosterRowDTO {
        private Long employeeId;
        private String employeeCode;
        private String employeeName;
        private String department;
        private List<RosterEntryDTO> assignments;
    }
}
