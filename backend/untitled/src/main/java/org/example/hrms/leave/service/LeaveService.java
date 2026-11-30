package org.example.hrms.leave.service;

import lombok.RequiredArgsConstructor;
import org.example.hrms.exception.ConflictException;
import org.example.hrms.exception.ForbiddenOperationException;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.leave.dto.LeaveResponseDTO;
import org.example.hrms.leave.entity.LeaveBalance;
import org.example.hrms.leave.entity.LeaveRequest;
import org.example.hrms.leave.entity.LeaveType;
import org.example.hrms.leave.enums.LeaveStatus;
import org.example.hrms.leave.repository.LeaveBalanceRepository;
import org.example.hrms.leave.repository.LeaveRequestRepository;
import org.example.hrms.leave.repository.LeaveTypeRepository;
import org.example.hrms.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final org.example.hrms.repository.UserRepository userRepository;

    public List<LeaveResponseDTO> getPendingLeavesForManager(User manager) {

        List<LeaveRequest> leaves;
        if (manager.getRole() == org.example.hrms.enums.Role.ADMIN ||
                "mohit@gmail.com".equalsIgnoreCase(manager.getEmail()) ||
                "goutamashish025@gmail.com".equalsIgnoreCase(manager.getEmail()) ||
                "ashish@gmail.com".equalsIgnoreCase(manager.getEmail())) {
            leaves = leaveRequestRepository.findByStatus(LeaveStatus.PENDING).stream()
                    .filter(l -> !java.util.Objects.equals(l.getEmployee().getId(), manager.getId()))
                    .toList();
        } else {
            leaves = leaveRequestRepository.findTwoLevelPendingLeavesForManager(manager, LeaveStatus.PENDING).stream()
                    .filter(l -> !java.util.Objects.equals(l.getEmployee().getId(), manager.getId()))
                    .toList();
        }

        return leaves.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public boolean isAuthorizedApprover(User employee, User manager) {
        if (employee == null || manager == null) return false;
        if (java.util.Objects.equals(employee.getId(), manager.getId())) return false;
        if (manager.getRole() == org.example.hrms.enums.Role.ADMIN) return true;
        if ("mohit@gmail.com".equalsIgnoreCase(manager.getEmail()) ||
                "goutamashish025@gmail.com".equalsIgnoreCase(manager.getEmail()) ||
                "ashish@gmail.com".equalsIgnoreCase(manager.getEmail())) {
            return true;
        }
        // Level 1: Direct Manager B
        if (employee.getManager() != null && java.util.Objects.equals(employee.getManager().getId(), manager.getId())) {
            return true;
        }
        // Level 2: Skip-level Manager C (B's manager)
        if (employee.getManager() != null && employee.getManager().getManager() != null &&
                java.util.Objects.equals(employee.getManager().getManager().getId(), manager.getId())) {
            return true;
        }
        return false;
    }

    @Transactional
    public LeaveResponseDTO applyLeave(User employee,
                                   Long leaveTypeId,
                                   LocalDate startDate,
                                   LocalDate endDate,
                                   Boolean isHalfDay,
                                   String reason) {

        // 1️⃣ Get Leave Type
        LeaveType leaveType = leaveTypeRepository.findById(leaveTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave Type not found"));

        // 2️⃣ Date validation
        if (Boolean.TRUE.equals(isHalfDay)) {
            if (!startDate.equals(endDate)) {
                throw new IllegalArgumentException("Half-day leave must have the same start and end date");
            }
        } else if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // 3️⃣ Strict Overlap Check
        boolean overlap = leaveRequestRepository
                .existsByEmployeeAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employee,
                        endDate,
                        startDate
                );

        if (overlap) {
            throw new ConflictException("Leave dates overlap with existing leave");
        }

        // 4️⃣ Get or auto-initialize Leave Balance
        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeAndLeaveType(employee, leaveType)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .employee(employee)
                        .leaveType(leaveType)
                        .totalAllocated(Double.valueOf(leaveType.getYearlyAllocation()))
                        .usedLeaves(0.0)
                        .remainingLeaves(Double.valueOf(leaveType.getYearlyAllocation()))
                        .build()));

        // 5️⃣ Calculate total days
        double totalDays = Boolean.TRUE.equals(isHalfDay)
                ? 0.5
                : ChronoUnit.DAYS.between(startDate, endDate) + 1;

        // 6️⃣ Check remaining balance
        if (balance.getRemainingLeaves() < totalDays) {
            throw new ConflictException("Insufficient leave balance");
        }

        // 7️⃣ Create leave request
        LeaveRequest leaveRequest = LeaveRequest.builder()
                .employee(employee)
                .leaveType(leaveType)
                .startDate(startDate)
                .endDate(endDate)
                .isHalfDay(isHalfDay)
                .totalDays(totalDays)
                .reason(reason)
                .status(LeaveStatus.PENDING)
                .appliedDate(LocalDate.now())
                .build();

        return toResponseDTO(leaveRequestRepository.save(leaveRequest));
    }

    @Transactional
    public LeaveResponseDTO updateLeaveStatus(Long leaveId, User manager, LeaveStatus newStatus) {

        LeaveRequest leave = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));

        if (!isAuthorizedApprover(leave.getEmployee(), manager)) {
            throw new ForbiddenOperationException("You are not authorized to approve this leave");
        }

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new ConflictException("Leave already processed");
        }

        if (newStatus == LeaveStatus.APPROVED) {
            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeAndLeaveType(leave.getEmployee(), leave.getLeaveType())
                    .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                            .employee(leave.getEmployee())
                            .leaveType(leave.getLeaveType())
                            .totalAllocated(Double.valueOf(leave.getLeaveType().getYearlyAllocation()))
                            .usedLeaves(0.0)
                            .remainingLeaves(Double.valueOf(leave.getLeaveType().getYearlyAllocation()))
                            .build()));

            double days = leave.getTotalDays();

            if (balance.getRemainingLeaves() < days) {
                throw new ConflictException("Not enough leave balance");
            }

            balance.setRemainingLeaves(balance.getRemainingLeaves() - days);
            balance.setUsedLeaves(balance.getUsedLeaves() + days);
            leaveBalanceRepository.save(balance);
        }

        leave.setStatus(newStatus);
        leave.setApprovedBy(manager);

        leaveRequestRepository.save(leave);

        return toResponseDTO(leave);
    }

    @Transactional
    public LeaveResponseDTO cancelLeave(Long leaveId, User employee) {

        LeaveRequest leave = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));

        // 🔐 Only owner can cancel
        if (!leave.getEmployee().getId().equals(employee.getId())) {
            throw new ForbiddenOperationException("You are not allowed to cancel this leave");
        }

        // ❌ Cannot cancel rejected
        if (leave.getStatus() == LeaveStatus.REJECTED) {
            throw new ConflictException("Rejected leave cannot be cancelled");
        }

        // 🔁 If approved → restore balance
        if (leave.getStatus() == LeaveStatus.APPROVED) {

            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeAndLeaveType(
                            leave.getEmployee(),
                            leave.getLeaveType())
                    .orElseThrow(() -> new ResourceNotFoundException("Leave balance not found"));

            double days = leave.getTotalDays();

            balance.setRemainingLeaves(balance.getRemainingLeaves() + days);
            balance.setUsedLeaves(balance.getUsedLeaves() - days);

            leaveBalanceRepository.save(balance);
        }

        leave.setStatus(LeaveStatus.CANCELLED);
        leaveRequestRepository.save(leave);

        return toResponseDTO(leave);
    }

    public List<LeaveResponseDTO> getLeavesByUser(User user) {
        return leaveRequestRepository.findByEmployee(user).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public List<LeaveType> getAllLeaveTypes() {
        return leaveTypeRepository.findAll();
    }

    @Transactional
    public List<org.example.hrms.leave.dto.LeaveBalanceDTO> getUserLeaveBalances(User employee) {
        List<LeaveBalance> balances = leaveBalanceRepository.findByEmployee(employee);
        List<LeaveType> allTypes = leaveTypeRepository.findAll();

        if (allTypes.isEmpty()) {
            allTypes = List.of(
                    leaveTypeRepository.save(LeaveType.builder().name("Casual Leave").build()),
                    leaveTypeRepository.save(LeaveType.builder().name("Sick Leave").build()),
                    leaveTypeRepository.save(LeaveType.builder().name("Privilege / Earned Leave").build()),
                    leaveTypeRepository.save(LeaveType.builder().name("Optional Holiday").build())
            );
        }

        if (balances.isEmpty() || balances.size() < allTypes.size()) {
            for (LeaveType type : allTypes) {
                boolean exists = balances.stream().anyMatch(b -> b.getLeaveType().getId().equals(type.getId()));
                if (!exists) {
                    double defaultDays = 12.0;
                    String lower = type.getName().toLowerCase();
                    if (lower.contains("sick")) defaultDays = 10.0;
                    else if (lower.contains("privilege") || lower.contains("earned")) defaultDays = 15.0;
                    else if (lower.contains("optional")) defaultDays = 2.0;

                    LeaveBalance newBal = LeaveBalance.builder()
                            .employee(employee)
                            .leaveType(type)
                            .totalAllocated(defaultDays)
                            .usedLeaves(0.0)
                            .remainingLeaves(defaultDays)
                            .build();
                    balances.add(leaveBalanceRepository.save(newBal));
                }
            }
        }

        return balances.stream().map(b -> {
            String badge = "bg-primary";
            String lower = b.getLeaveType().getName().toLowerCase();
            if (lower.contains("sick")) badge = "bg-danger";
            else if (lower.contains("casual")) badge = "bg-success";
            else if (lower.contains("earned") || lower.contains("privilege")) badge = "bg-info";
            else if (lower.contains("optional")) badge = "bg-warning text-dark";

            return org.example.hrms.leave.dto.LeaveBalanceDTO.builder()
                    .leaveTypeId(b.getLeaveType().getId())
                    .leaveTypeName(b.getLeaveType().getName())
                    .totalAllocated(b.getTotalAllocated())
                    .usedLeaves(b.getUsedLeaves())
                    .remainingLeaves(b.getRemainingLeaves())
                    .badgeClass(badge)
                    .build();
        }).toList();
    }

    public List<org.example.hrms.leave.dto.TeammateOnLeaveDTO> getTeammatesOnLeave(User employee, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return List.of();
        }

        List<User> teammates = new java.util.ArrayList<>();
        if (employee.getDepartment() != null && !employee.getDepartment().isBlank()) {
            teammates.addAll(userRepository.findByDepartmentIgnoreCase(employee.getDepartment()));
        }
        if (employee.getManager() != null) {
            teammates.addAll(userRepository.findByManager(employee.getManager()));
        }

        List<User> distinctTeammates = teammates.stream()
                .filter(u -> !u.getId().equals(employee.getId()))
                .distinct()
                .toList();

        if (distinctTeammates.isEmpty()) {
            return List.of();
        }

        List<LeaveStatus> activeStatuses = List.of(LeaveStatus.APPROVED, LeaveStatus.PENDING);
        List<LeaveRequest> overlappingLeaves = leaveRequestRepository.findOverlappingLeavesForEmployees(
                distinctTeammates, activeStatuses, startDate, endDate
        );

        return overlappingLeaves.stream().map(l -> org.example.hrms.leave.dto.TeammateOnLeaveDTO.builder()
                .id(l.getId())
                .employeeName(l.getEmployee().getFirstName() + " " + l.getEmployee().getLastName())
                .employeeCode(l.getEmployee().getEmployeeCode())
                .department(l.getEmployee().getDepartment())
                .designation(l.getEmployee().getDesignation())
                .leaveType(l.getLeaveType() != null ? l.getLeaveType().getName() : "Leave")
                .startDate(l.getStartDate())
                .endDate(l.getEndDate())
                .totalDays(l.getTotalDays())
                .status(l.getStatus().name())
                .build()
        ).toList();
    }

    private LeaveResponseDTO toResponseDTO(LeaveRequest leave) {
        return LeaveResponseDTO.builder()
                .id(leave.getId())
                .employeeName(
                        leave.getEmployee().getFirstName() + " " +
                                leave.getEmployee().getLastName()
                )
                .leaveType(leave.getLeaveType().getName())
                .status(leave.getStatus().name())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .totalDays(leave.getTotalDays())
                .reason(leave.getReason())
                .build();
    }
}
