package org.example.hrms.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.attendance.entity.Attendance;
import org.example.hrms.attendance.entity.WorkRequest;
import org.example.hrms.attendance.enums.WorkRequestStatus;
import org.example.hrms.attendance.repository.AttendanceRepository;
import org.example.hrms.attendance.repository.WorkRequestRepository;
import org.example.hrms.dto.Team360DTOs.*;
import org.example.hrms.enums.Role;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.leave.entity.LeaveBalance;
import org.example.hrms.leave.entity.LeaveRequest;
import org.example.hrms.leave.enums.LeaveStatus;
import org.example.hrms.leave.repository.LeaveBalanceRepository;
import org.example.hrms.leave.repository.LeaveRequestRepository;
import org.example.hrms.model.User;
import org.example.hrms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamHubService {

    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final WorkRequestRepository workRequestRepository;

    /**
     * Resolves the list of employees belonging to this manager's team.
     * If user is HR/Admin, allows viewing all or department staff.
     * If a Manager has no direct reports mapped yet, automatically assigns 5 team members.
     */
    @Transactional
    public List<User> getDirectReportsForManager(User manager) {
        List<User> reports = userRepository.findByManager(manager);

        if (reports.isEmpty()) {
            if (manager.getRole() == Role.ADMIN || manager.getRole() == Role.HR_MANAGER) {
                // Admins/HR see department peers or active employees
                reports = userRepository.findByDepartmentIgnoreCase(manager.getDepartment());
                if (reports.isEmpty()) {
                    reports = userRepository.findAll().stream()
                            .filter(u -> !Objects.equals(u.getId(), manager.getId()))
                            .limit(10)
                            .collect(Collectors.toList());
                }
            } else if (manager.getRole() == Role.MANAGER) {
                // View direct reports or department team members without altering hierarchy
                reports = userRepository.findByDepartmentIgnoreCase(manager.getDepartment()).stream()
                        .filter(u -> !Objects.equals(u.getId(), manager.getId()))
                        .limit(10)
                        .collect(Collectors.toList());
            } else if (manager.getRole() == Role.EMPLOYEE) {
                if (manager.getManager() != null) {
                    reports = userRepository.findByManager(manager.getManager()).stream()
                            .filter(u -> !Objects.equals(u.getId(), manager.getId()))
                            .collect(Collectors.toList());
                    reports.add(0, manager.getManager());
                } else if (manager.getDepartment() != null && !manager.getDepartment().isBlank()) {
                    reports = userRepository.findByDepartmentIgnoreCase(manager.getDepartment()).stream()
                            .filter(u -> !Objects.equals(u.getId(), manager.getId()))
                            .collect(Collectors.toList());
                }
                if (reports.isEmpty()) {
                    reports = userRepository.findAll().stream()
                            .filter(u -> !Objects.equals(u.getId(), manager.getId()))
                            .limit(8)
                            .collect(Collectors.toList());
                }
            }
        }
        return reports;
    }

    /**
     * Complete Team 360 Overview with today's real-time presence & counters.
     */
    @Transactional(readOnly = true)
    public TeamHubOverviewDTO getHubOverview(User manager) {
        List<User> members = getDirectReportsForManager(manager);
        LocalDate today = LocalDate.now();

        if (members.isEmpty()) {
            return TeamHubOverviewDTO.builder()
                    .totalMembers(0)
                    .presentToday(0)
                    .wfhToday(0)
                    .onLeaveToday(0)
                    .notCheckedInToday(0)
                    .pendingLeaveRequests(0)
                    .pendingWfhRequests(0)
                    .managerName(manager.getFirstName() + " " + manager.getLastName())
                    .managerDepartment(manager.getDepartment())
                    .members(Collections.emptyList())
                    .build();
        }

        // 1. Fetch Today's Attendance
        Map<Long, Attendance> attendanceMap = attendanceRepository.findByEmployeeInAndDate(members, today)
                .stream().collect(Collectors.toMap(a -> a.getEmployee().getId(), a -> a, (k1, k2) -> k1));

        // 2. Fetch Active Leaves Today
        List<LeaveRequest> activeLeaves = leaveRequestRepository.findActiveLeavesOnDate(LeaveStatus.APPROVED, today);
        Set<Long> onLeaveUserIds = activeLeaves.stream()
                .map(l -> l.getEmployee().getId())
                .collect(Collectors.toSet());

        // 3. Fetch Active WFH Today
        List<WorkRequest> activeWfh = workRequestRepository.findActiveWorkRequestsOnDate(WorkRequestStatus.APPROVED, today);
        Set<Long> wfhUserIds = activeWfh.stream()
                .map(w -> w.getEmployee().getId())
                .collect(Collectors.toSet());

        // 4. Fetch Leave Balances
        List<LeaveBalance> allBalances = leaveBalanceRepository.findByEmployeeIn(members);
        Map<Long, List<LeaveBalance>> balanceMap = allBalances.stream()
                .collect(Collectors.groupingBy(b -> b.getEmployee().getId()));

        int presentCount = 0;
        int wfhCount = 0;
        int leaveCount = 0;
        int notCheckedInCount = 0;

        List<TeamMemberCardDTO> memberCards = new ArrayList<>();

        for (User emp : members) {
            String status = "NOT_CHECKED_IN";
            LocalTime checkIn = null;
            LocalTime checkOut = null;
            Double hours = 0.0;

            if (onLeaveUserIds.contains(emp.getId())) {
                status = "ON_LEAVE";
                leaveCount++;
            } else if (wfhUserIds.contains(emp.getId())) {
                status = "WORK_FROM_HOME";
                wfhCount++;
            } else if (attendanceMap.containsKey(emp.getId())) {
                Attendance att = attendanceMap.get(emp.getId());
                checkIn = att.getCheckIn();
                checkOut = att.getCheckOut();
                status = "IN_OFFICE";
                presentCount++;
                if (checkIn != null) {
                    LocalTime end = (checkOut != null) ? checkOut : LocalTime.now();
                    long minutes = Duration.between(checkIn, end).toMinutes();
                    hours = Math.max(0.0, Math.round((minutes / 60.0) * 10.0) / 10.0);
                }
            } else {
                notCheckedInCount++;
            }

            // Balances
            double casual = 12.0;
            double sick = 8.0;
            double paid = 15.0;
            List<LeaveBalance> empBalances = balanceMap.get(emp.getId());
            if (empBalances != null) {
                for (LeaveBalance b : empBalances) {
                    String lt = (b.getLeaveType() != null && b.getLeaveType().getName() != null)
                            ? b.getLeaveType().getName().toUpperCase() : "";
                    double rem = b.getRemainingLeaves() != null ? b.getRemainingLeaves() : 0.0;
                    if (lt.contains("CASUAL")) casual = rem;
                    else if (lt.contains("SICK")) sick = rem;
                    else if (lt.contains("PAID") || lt.contains("EARNED")) paid = rem;
                }
            }

            memberCards.add(TeamMemberCardDTO.builder()
                    .id(emp.getId())
                    .employeeCode(emp.getEmployeeCode())
                    .firstName(emp.getFirstName())
                    .lastName(emp.getLastName())
                    .email(emp.getEmail())
                    .phone(emp.getPhone())
                    .designation(emp.getDesignation())
                    .department(emp.getDepartment())
                    .dateOfJoining(emp.getDateOfJoining())
                    .active(emp.getActive())
                    .todayStatus(status)
                    .checkInTime(checkIn)
                    .checkOutTime(checkOut)
                    .hoursWorkedToday(hours)
                    .casualLeaveRemaining(casual)
                    .sickLeaveRemaining(sick)
                    .paidLeaveRemaining(paid)
                    .build());
        }

        // Pending counts
        int pendingLeaves = leaveRequestRepository.findByEmployeeInAndStatus(members, LeaveStatus.PENDING).size();
        int pendingWfh = workRequestRepository.findByEmployeeInAndStatus(members, WorkRequestStatus.PENDING).size();

        return TeamHubOverviewDTO.builder()
                .totalMembers(members.size())
                .presentToday(presentCount)
                .wfhToday(wfhCount)
                .onLeaveToday(leaveCount)
                .notCheckedInToday(notCheckedInCount)
                .pendingLeaveRequests(pendingLeaves)
                .pendingWfhRequests(pendingWfh)
                .managerName(manager.getFirstName() + " " + manager.getLastName())
                .managerDepartment(manager.getDepartment())
                .members(memberCards)
                .build();
    }

    /**
     * Team Attendance history / daily roster.
     */
    @Transactional(readOnly = true)
    public List<TeamAttendanceLogDTO> getTeamAttendance(User manager, LocalDate date) {
        List<User> members = getDirectReportsForManager(manager);
        if (members.isEmpty()) return Collections.emptyList();

        LocalDate queryDate = (date != null) ? date : LocalDate.now();
        List<Attendance> attendances = attendanceRepository.findByEmployeeInAndDate(members, queryDate);
        Map<Long, Attendance> map = attendances.stream()
                .collect(Collectors.toMap(a -> a.getEmployee().getId(), a -> a, (k1, k2) -> k1));

        List<TeamAttendanceLogDTO> result = new ArrayList<>();
        for (User emp : members) {
            Attendance att = map.get(emp.getId());
            LocalTime in = (att != null) ? att.getCheckIn() : null;
            LocalTime out = (att != null) ? att.getCheckOut() : null;
            String status = (att != null && att.getStatus() != null) ? att.getStatus().name() : "ABSENT";
            Double hours = 0.0;
            if (in != null) {
                LocalTime end = (out != null) ? out : LocalTime.now();
                long mins = Duration.between(in, end).toMinutes();
                hours = Math.max(0.0, Math.round((mins / 60.0) * 10.0) / 10.0);
            }

            result.add(TeamAttendanceLogDTO.builder()
                    .id(att != null ? att.getId() : null)
                    .employeeId(emp.getId())
                    .employeeName(emp.getFirstName() + " " + emp.getLastName())
                    .employeeCode(emp.getEmployeeCode())
                    .department(emp.getDepartment())
                    .date(queryDate)
                    .checkIn(in)
                    .checkOut(out)
                    .status(status)
                    .hoursWorked(hours)
                    .withinGeofence(att != null)
                    .build());
        }
        return result;
    }

    /**
     * Team Leaves Ledger with status filter.
     */
    @Transactional(readOnly = true)
    public List<TeamLeaveRecordDTO> getTeamLeaves(User manager, String status) {
        List<User> members = getDirectReportsForManager(manager);
        if (members.isEmpty()) return Collections.emptyList();

        List<LeaveRequest> requests;
        if (status != null && !status.equalsIgnoreCase("ALL")) {
            try {
                LeaveStatus ls = LeaveStatus.valueOf(status.toUpperCase());
                requests = leaveRequestRepository.findByEmployeeInAndStatus(members, ls);
            } catch (Exception e) {
                requests = leaveRequestRepository.findByEmployeeIn(members);
            }
        } else {
            requests = leaveRequestRepository.findByEmployeeIn(members);
        }

        return requests.stream()
                .sorted(Comparator.comparing(LeaveRequest::getStartDate).reversed())
                .map(r -> {
                    String ltName = (r.getLeaveType() != null && r.getLeaveType().getName() != null)
                            ? r.getLeaveType().getName() : "General Leave";
                    int days = 1;
                    if (r.getStartDate() != null && r.getEndDate() != null) {
                        days = (int) (r.getEndDate().toEpochDay() - r.getStartDate().toEpochDay() + 1);
                    }
                    return TeamLeaveRecordDTO.builder()
                            .id(r.getId())
                            .employeeId(r.getEmployee().getId())
                            .employeeName(r.getEmployee().getFirstName() + " " + r.getEmployee().getLastName())
                            .employeeCode(r.getEmployee().getEmployeeCode())
                            .leaveType(ltName)
                            .startDate(r.getStartDate())
                            .endDate(r.getEndDate())
                            .days(Math.max(1, days))
                            .reason(r.getReason())
                            .status(r.getStatus() != null ? r.getStatus().name() : "PENDING")
                            .appliedAt(r.getStartDate())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Team WFH requests with status filter.
     */
    @Transactional(readOnly = true)
    public List<TeamWfhRecordDTO> getTeamWfh(User manager, String status) {
        List<User> members = getDirectReportsForManager(manager);
        if (members.isEmpty()) return Collections.emptyList();

        List<WorkRequest> requests;
        if (status != null && !status.equalsIgnoreCase("ALL")) {
            try {
                WorkRequestStatus ws = WorkRequestStatus.valueOf(status.toUpperCase());
                requests = workRequestRepository.findByEmployeeInAndStatus(members, ws);
            } catch (Exception e) {
                requests = workRequestRepository.findByEmployeeIn(members);
            }
        } else {
            requests = workRequestRepository.findByEmployeeIn(members);
        }

        return requests.stream()
                .sorted(Comparator.comparing(WorkRequest::getDate).reversed())
                .map(w -> TeamWfhRecordDTO.builder()
                        .id(w.getId())
                        .employeeId(w.getEmployee().getId())
                        .employeeName(w.getEmployee().getFirstName() + " " + w.getEmployee().getLastName())
                        .employeeCode(w.getEmployee().getEmployeeCode())
                        .date(w.getDate())
                        .reason(w.getReason())
                        .status(w.getStatus() != null ? w.getStatus().name() : "PENDING")
                        .appliedAt(w.getDate())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * One-click Action (Approve / Reject) for Team Leave Request.
     */
    @Transactional
    public void actionLeave(Long leaveId, User manager, String action, String remarks) {
        LeaveRequest req = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));

        if ("APPROVE".equalsIgnoreCase(action)) {
            req.setStatus(LeaveStatus.APPROVED);
        } else if ("REJECT".equalsIgnoreCase(action)) {
            req.setStatus(LeaveStatus.REJECTED);
        }
        leaveRequestRepository.save(req);
    }

    /**
     * One-click Action (Approve / Reject) for Team WFH Request.
     */
    @Transactional
    public void actionWfh(Long wfhId, User manager, String action, String remarks) {
        WorkRequest req = workRequestRepository.findById(wfhId)
                .orElseThrow(() -> new ResourceNotFoundException("WFH request not found"));

        if ("APPROVE".equalsIgnoreCase(action)) {
            req.setStatus(WorkRequestStatus.APPROVED);
        } else if ("REJECT".equalsIgnoreCase(action)) {
            req.setStatus(WorkRequestStatus.REJECTED);
        }
        workRequestRepository.save(req);
    }
}
