package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.hrms.attendance.dto.AttendanceResponseDTO;
import org.example.hrms.attendance.entity.Attendance;
import org.example.hrms.attendance.entity.WorkRequest;
import org.example.hrms.attendance.enums.AttendanceStatus;
import org.example.hrms.attendance.enums.WorkRequestStatus;
import org.example.hrms.attendance.repository.AttendanceRepository;
import org.example.hrms.attendance.repository.WorkRequestRepository;
import org.example.hrms.dto.DashboardStatsDTO;
import org.example.hrms.leave.entity.LeaveBalance;
import org.example.hrms.leave.entity.LeaveRequest;
import org.example.hrms.leave.entity.LeaveType;
import org.example.hrms.leave.enums.LeaveStatus;
import org.example.hrms.leave.repository.LeaveBalanceRepository;
import org.example.hrms.leave.repository.LeaveRequestRepository;
import org.example.hrms.leave.repository.LeaveTypeRepository;
import org.example.hrms.model.Holiday;
import org.example.hrms.model.User;
import org.example.hrms.repository.HolidayRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final WorkRequestRepository workRequestRepository;
    private final AttendanceRepository attendanceRepository;
    private final HolidayRepository holidayRepository;

    @PostConstruct
    public void initHolidaysIfEmpty() {
        if (holidayRepository.count() == 0) {
            int currentYear = LocalDate.now().getYear();
            List<Holiday> defaultHolidays = List.of(
                    Holiday.builder().name("New Year's Day").holidayDate(LocalDate.of(currentYear, 1, 1)).type("Public").build(),
                    Holiday.builder().name("Republic Day").holidayDate(LocalDate.of(currentYear, 1, 26)).type("National").build(),
                    Holiday.builder().name("Holi").holidayDate(LocalDate.of(currentYear, 3, 25)).type("Festival").build(),
                    Holiday.builder().name("Independence Day").holidayDate(LocalDate.of(currentYear, 8, 15)).type("National").build(),
                    Holiday.builder().name("Gandhi Jayanti").holidayDate(LocalDate.of(currentYear, 10, 2)).type("National").build(),
                    Holiday.builder().name("Diwali").holidayDate(LocalDate.of(currentYear, 11, 1)).type("Festival").build(),
                    Holiday.builder().name("Christmas").holidayDate(LocalDate.of(currentYear, 12, 25)).type("Public").build(),
                    Holiday.builder().name("Republic Day").holidayDate(LocalDate.of(currentYear + 1, 1, 26)).type("National").build()
            );

            for (Holiday h : defaultHolidays) {
                h.setDayOfWeek(h.getHolidayDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
                holidayRepository.save(h);
            }
        }
    }

    @Transactional(readOnly = true)
    public DashboardStatsDTO getDashboardStats(User user) {
        LocalDate today = LocalDate.now();

        // 1. User Leave Balances
        List<LeaveBalance> balances = leaveBalanceRepository.findByEmployee(user);
        double totalRemaining = 0.0;
        List<DashboardStatsDTO.LeaveBalanceItemDTO> leaveBalanceItems = new ArrayList<>();

        if (balances != null && !balances.isEmpty()) {
            for (LeaveBalance lb : balances) {
                double remaining = lb.getRemainingLeaves() != null ? lb.getRemainingLeaves() : 0.0;
                totalRemaining += remaining;
                leaveBalanceItems.add(DashboardStatsDTO.LeaveBalanceItemDTO.builder()
                        .leaveTypeName(lb.getLeaveType() != null ? lb.getLeaveType().getName() : "Leave")
                        .remainingLeaves(remaining)
                        .totalAllocated(lb.getTotalAllocated() != null ? lb.getTotalAllocated() : 0.0)
                        .usedLeaves(lb.getUsedLeaves() != null ? lb.getUsedLeaves() : 0.0)
                        .build());
            }
        } else {
            // Fallback: list all leave types with 0 balances
            List<LeaveType> types = leaveTypeRepository.findAll();
            for (LeaveType lt : types) {
                leaveBalanceItems.add(DashboardStatsDTO.LeaveBalanceItemDTO.builder()
                        .leaveTypeName(lt.getName())
                        .remainingLeaves(0.0)
                        .totalAllocated((double) (lt.getYearlyAllocation() != null ? lt.getYearlyAllocation() : 0))
                        .usedLeaves(0.0)
                        .build());
            }
        }

        // 2. Employees On Leave Today
        List<LeaveRequest> activeLeaves = leaveRequestRepository.findActiveLeavesOnDate(LeaveStatus.APPROVED, today);
        List<DashboardStatsDTO.EmployeeStatusDTO> onLeaveTodayList = activeLeaves.stream().map(lr -> {
            User emp = lr.getEmployee();
            String fullName = (emp.getFirstName() != null ? emp.getFirstName() : "") + " " + (emp.getLastName() != null ? emp.getLastName() : "");
            return DashboardStatsDTO.EmployeeStatusDTO.builder()
                    .id(emp.getId())
                    .name(fullName.trim())
                    .employeeCode(emp.getEmployeeCode())
                    .department(emp.getDepartment())
                    .designation(emp.getDesignation())
                    .subtitle(lr.getLeaveType() != null ? lr.getLeaveType().getName() : "On Leave")
                    .badge("On Leave")
                    .avatarUrl(buildAvatarUrl(fullName.trim()))
                    .build();
        }).collect(Collectors.toList());

        // 3. Employees Working Remotely Today
        List<WorkRequest> activeWorkRequests = workRequestRepository.findActiveWorkRequestsOnDate(WorkRequestStatus.APPROVED, today);
        List<DashboardStatsDTO.EmployeeStatusDTO> workingRemotelyList = activeWorkRequests.stream()
                .filter(wr -> wr.getType() == AttendanceStatus.WFH)
                .map(wr -> {
                    User emp = wr.getEmployee();
                    String fullName = (emp.getFirstName() != null ? emp.getFirstName() : "") + " " + (emp.getLastName() != null ? emp.getLastName() : "");
                    return DashboardStatsDTO.EmployeeStatusDTO.builder()
                            .id(emp.getId())
                            .name(fullName.trim())
                            .employeeCode(emp.getEmployeeCode())
                            .department(emp.getDepartment())
                            .designation(emp.getDesignation())
                            .subtitle(emp.getDesignation() != null ? emp.getDesignation() : "Working Remotely")
                            .badge("Remote")
                            .avatarUrl(buildAvatarUrl(fullName.trim()))
                            .build();
                }).collect(Collectors.toList());

        // 4. Birthdays & Work Anniversaries (Upcoming in 30 days)
        List<User> allUsers = userRepository.findAll();
        List<DashboardStatsDTO.EmployeeStatusDTO> birthdaysToday = new ArrayList<>();
        List<DashboardStatsDTO.EmployeeStatusDTO> anniversariesToday = new ArrayList<>();
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM dd");

        for (User u : allUsers) {
            String fullName = ((u.getFirstName() != null ? u.getFirstName() : "") + " " + (u.getLastName() != null ? u.getLastName() : "")).trim();
            if (fullName.isBlank()) fullName = u.getEmail();

            if (u.getDateOfBirth() != null) {
                LocalDate nextBday = u.getDateOfBirth().withYear(today.getYear());
                if (nextBday.isBefore(today)) {
                    nextBday = nextBday.plusYears(1);
                }
                long daysUntil = java.time.temporal.ChronoUnit.DAYS.between(today, nextBday);
                if (daysUntil <= 30) {
                    String sub = daysUntil == 0 ? "Today! 🎂" : (daysUntil == 1 ? "Tomorrow 🎈" : "In " + daysUntil + " days (" + nextBday.format(dateFmt) + ")");
                    birthdaysToday.add(DashboardStatsDTO.EmployeeStatusDTO.builder()
                            .id(u.getId())
                            .name(fullName)
                            .employeeCode(u.getEmployeeCode())
                            .department(u.getDepartment())
                            .designation(u.getDesignation())
                            .subtitle(sub)
                            .badge(daysUntil == 0 ? "Today! 🎉" : "Upcoming")
                            .avatarUrl(buildAvatarUrl(fullName))
                            .build());
                }
            }

            if (u.getDateOfJoining() != null && u.getDateOfJoining().getYear() < today.getYear()) {
                LocalDate nextAnniv = u.getDateOfJoining().withYear(today.getYear());
                if (nextAnniv.isBefore(today)) {
                    nextAnniv = nextAnniv.plusYears(1);
                }
                long daysUntil = java.time.temporal.ChronoUnit.DAYS.between(today, nextAnniv);
                int years = nextAnniv.getYear() - u.getDateOfJoining().getYear();

                if (daysUntil <= 30 && years > 0) {
                    String sub = years + (years == 1 ? " Year Milestone" : " Years Milestone") + (daysUntil == 0 ? " · Today! 🎊" : " · In " + daysUntil + " days");
                    anniversariesToday.add(DashboardStatsDTO.EmployeeStatusDTO.builder()
                            .id(u.getId())
                            .name(fullName)
                            .employeeCode(u.getEmployeeCode())
                            .department(u.getDepartment())
                            .designation(u.getDesignation())
                            .subtitle(sub)
                            .badge(daysUntil == 0 ? "Today! 🎊" : years + " Yr")
                            .avatarUrl(buildAvatarUrl(fullName))
                            .build());
                }
            }
        }

        // 5. Upcoming Holidays
        List<Holiday> holidays = holidayRepository.findByHolidayDateGreaterThanEqualOrderByHolidayDateAsc(today);
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd");
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM");

        List<DashboardStatsDTO.HolidayDTO> holidayDTOs = holidays.stream()
                .limit(5)
                .map(h -> DashboardStatsDTO.HolidayDTO.builder()
                        .id(h.getId())
                        .name(h.getName())
                        .date(h.getHolidayDate())
                        .dayOfWeek(h.getDayOfWeek() != null ? h.getDayOfWeek() : h.getHolidayDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH))
                        .day(h.getHolidayDate().format(dayFormatter))
                        .month(h.getHolidayDate().format(monthFormatter))
                        .type(h.getType())
                        .build())
                .collect(Collectors.toList());

        // 6. Today's Attendance for Current User
        Attendance attendance = attendanceRepository.findByEmployeeAndDate(user, today).orElse(null);
        AttendanceResponseDTO attendanceDTO = null;
        if (attendance != null) {
            attendanceDTO = AttendanceResponseDTO.builder()
                    .id(attendance.getId())
                    .date(attendance.getDate())
                    .checkIn(attendance.getCheckIn())
                    .checkOut(attendance.getCheckOut())
                    .status(attendance.getStatus() != null ? attendance.getStatus().name() : null)
                    .build();
        }

        return DashboardStatsDTO.builder()
                .welcomeName(user.getFirstName())
                .employeeCode(user.getEmployeeCode())
                .designation(user.getDesignation())
                .department(user.getDepartment())
                .role(user.getRole() != null ? user.getRole().name() : null)
                .totalRemainingLeaveBalance(totalRemaining)
                .leaveBalances(leaveBalanceItems)
                .onLeaveTodayCount(onLeaveTodayList.size())
                .onLeaveTodayList(onLeaveTodayList)
                .workingRemotelyTodayCount(workingRemotelyList.size())
                .workingRemotelyTodayList(workingRemotelyList)
                .birthdaysTodayCount(birthdaysToday.size())
                .birthdaysTodayList(birthdaysToday)
                .workAnniversariesTodayCount(anniversariesToday.size())
                .workAnniversariesTodayList(anniversariesToday)
                .upcomingHolidays(holidayDTOs)
                .todayAttendance(attendanceDTO)
                .build();
    }

    private String buildAvatarUrl(String name) {
        if (name == null || name.isBlank()) {
            return "https://ui-avatars.com/api/?name=User&background=6366f1&color=fff";
        }
        return "https://ui-avatars.com/api/?name=" + URLEncoder.encode(name, StandardCharsets.UTF_8) + "&background=6366f1&color=fff";
    }
}
