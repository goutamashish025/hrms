package org.example.hrms.leave.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalanceDTO {
    private Long leaveTypeId;
    private String leaveTypeName;
    private Double totalAllocated;
    private Double usedLeaves;
    private Double remainingLeaves;
    private String badgeClass;
}
