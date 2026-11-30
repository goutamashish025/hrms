package org.example.hrms.dto;

import lombok.*;
import org.example.hrms.attendance.dto.AttendanceResponseDTO;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {

    private String welcomeName;
    private String employeeCode;
    private String designation;
    private String department;
    private String role;

    private Double totalRemainingLeaveBalance;
    private List<LeaveBalanceItemDTO> leaveBalances;

    private int onLeaveTodayCount;
    private List<EmployeeStatusDTO> onLeaveTodayList;

    private int workingRemotelyTodayCount;
    private List<EmployeeStatusDTO> workingRemotelyTodayList;

    private int birthdaysTodayCount;
    private List<EmployeeStatusDTO> birthdaysTodayList;

    private int workAnniversariesTodayCount;
    private List<EmployeeStatusDTO> workAnniversariesTodayList;

    private List<HolidayDTO> upcomingHolidays;
    private AttendanceResponseDTO todayAttendance;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LeaveBalanceItemDTO {
        private String leaveTypeName;
        private Double remainingLeaves;
        private Double totalAllocated;
        private Double usedLeaves;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeStatusDTO {
        private Long id;
        private String name;
        private String employeeCode;
        private String department;
        private String designation;
        private String subtitle;
        private String badge;
        private String avatarUrl;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HolidayDTO {
        private Long id;
        private String name;
        private LocalDate date;
        private String dayOfWeek;
        private String day;
        private String month;
        private String type;
    }
}
