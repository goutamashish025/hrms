package org.example.hrms.leave.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeammateOnLeaveDTO {
    private Long id;
    private String employeeName;
    private String employeeCode;
    private String department;
    private String designation;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double totalDays;
    private String status;
}
