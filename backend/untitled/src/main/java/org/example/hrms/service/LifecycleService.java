package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.LifecycleDTOs.*;
import org.example.hrms.enums.Role;
import org.example.hrms.exception.ResourceNotFoundException;
import org.example.hrms.leave.entity.LeaveBalance;
import org.example.hrms.leave.entity.LeaveType;
import org.example.hrms.leave.repository.LeaveBalanceRepository;
import org.example.hrms.leave.repository.LeaveTypeRepository;
import org.example.hrms.model.EmployeeExit;
import org.example.hrms.model.EmployeeShiftRoster;
import org.example.hrms.model.Shift;
import org.example.hrms.model.User;
import org.example.hrms.repository.EmployeeExitRepository;
import org.example.hrms.repository.EmployeeShiftRosterRepository;
import org.example.hrms.repository.ShiftRepository;
import org.example.hrms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LifecycleService {

    private final UserRepository userRepository;
    private final EmployeeExitRepository exitRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final ShiftRepository shiftRepository;
    private final EmployeeShiftRosterRepository rosterRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        if (exitRepository.count() == 0) {
            seedSampleExits();
        }
    }

    private void seedSampleExits() {
        try {
            List<User> users = userRepository.findAll();
            if (users.size() < 10) return;

            User emp1 = users.get(5); // e.g. EMP006
            User emp2 = users.get(6); // e.g. EMP007

            EmployeeExit exit1 = EmployeeExit.builder()
                    .employee(emp1)
                    .resignationDate(LocalDate.now().minusDays(15))
                    .proposedLastWorkingDay(LocalDate.now().plusDays(15))
                    .officialLastWorkingDay(LocalDate.now().plusDays(15))
                    .noticePeriodDays(30)
                    .reason("Pursuing Higher Studies (Master's in AI)")
                    .feedback("Incredible growth opportunity and supportive leadership team at the company.")
                    .status("IN_NOTICE")
                    .managerClearance(true)
                    .managerClearanceNotes("Knowledge transfer completed. All project repositories handed over to team lead.")
                    .itClearance(true)
                    .itClearanceNotes("Primary MacBook Pro returned and inspected in good condition.")
                    .financeClearance(false)
                    .hrClearance(true)
                    .hrClearanceNotes("Exit interview conducted.")
                    .finalSettlementAmount(142500.0)
                    .createdAt(LocalDateTime.now().minusDays(15))
                    .updatedAt(LocalDateTime.now().minusDays(2))
                    .build();

            EmployeeExit exit2 = EmployeeExit.builder()
                    .employee(emp2)
                    .resignationDate(LocalDate.now().minusDays(2))
                    .proposedLastWorkingDay(LocalDate.now().plusDays(28))
                    .officialLastWorkingDay(LocalDate.now().plusDays(28))
                    .noticePeriodDays(30)
                    .reason("Relocation to overseas branch")
                    .feedback("Great work culture.")
                    .status("SUBMITTED")
                    .createdAt(LocalDateTime.now().minusDays(2))
                    .updatedAt(LocalDateTime.now().minusDays(2))
                    .build();

            exitRepository.saveAll(List.of(exit1, exit2));
            log.info("Seeded initial employee exit / resignation records.");
        } catch (Exception e) {
            log.warn("Failed to seed exits: {}", e.getMessage());
        }
    }

    // ==========================================
    // 1. EMPLOYEE ONBOARDING (JOIN NEW EMPLOYEE)
    // ==========================================
    @Transactional
    public User onboardEmployee(OnboardEmployeeRequest req, String hrEmail) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email is already registered: " + req.getEmail());
        }

        // Generate next sequential unique employee code
        String employeeCode = generateNextEmployeeCode();

        // Password setup (default Admin@123 if not specified)
        String rawPassword = (req.getPassword() != null && !req.getPassword().isBlank()) ? req.getPassword() : "Admin@123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // Manager resolution
        User manager = null;
        if (req.getManagerId() != null && req.getManagerId() > 0) {
            manager = userRepository.findById(req.getManagerId()).orElse(null);
        }

        User newUser = new User();
        newUser.setEmployeeCode(employeeCode);
        newUser.setFirstName(req.getFirstName().trim());
        newUser.setLastName(req.getLastName().trim());
        newUser.setEmail(req.getEmail().trim().toLowerCase());
        newUser.setPhone(req.getPhone().trim());
        newUser.setPassword(encodedPassword);
        newUser.setDepartment(req.getDepartment() != null ? req.getDepartment().trim() : "Engineering");
        newUser.setDesignation(req.getDesignation() != null ? req.getDesignation().trim() : "Associate Software Engineer");
        newUser.setRole(req.getRole() != null ? req.getRole() : Role.EMPLOYEE);
        newUser.setManager(manager);
        newUser.setDateOfBirth(req.getDateOfBirth());
        newUser.setDateOfJoining(req.getDateOfJoining() != null ? req.getDateOfJoining() : LocalDate.now());
        newUser.setSalary(req.getSalary() != null ? req.getSalary() : 60000.0);
        newUser.setActive(true);

        User savedUser = userRepository.save(newUser);
        log.info("New employee onboarded: {} ({})", savedUser.getFirstName() + " " + savedUser.getLastName(), savedUser.getEmployeeCode());

        // Provision Leave Balances
        provisionInitialLeaveBalances(savedUser);

        // Assign Initial Shift Roster
        assignInitialShift(savedUser, req.getShiftId(), hrEmail);

        return savedUser;
    }

    private synchronized String generateNextEmployeeCode() {
        List<User> allUsers = userRepository.findAll();
        int maxNum = 0;
        for (User u : allUsers) {
            if (u.getEmployeeCode() != null && u.getEmployeeCode().toUpperCase().startsWith("EMP")) {
                try {
                    int num = Integer.parseInt(u.getEmployeeCode().substring(3).trim());
                    if (num > maxNum) maxNum = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("EMP%03d", maxNum + 1);
    }

    private void provisionInitialLeaveBalances(User employee) {
        List<LeaveType> leaveTypes = leaveTypeRepository.findAll();
        List<LeaveBalance> balances = new ArrayList<>();

        for (LeaveType lt : leaveTypes) {
            double alloc = lt.getYearlyAllocation() != null ? lt.getYearlyAllocation().doubleValue() : 12.0;
            balances.add(LeaveBalance.builder()
                    .employee(employee)
                    .leaveType(lt)
                    .totalAllocated(alloc)
                    .usedLeaves(0.0)
                    .remainingLeaves(alloc)
                    .build());
        }

        if (!balances.isEmpty()) {
            leaveBalanceRepository.saveAll(balances);
            log.info("Provisioned {} leave balance types for new employee {}.", balances.size(), employee.getEmployeeCode());
        }
    }

    private void assignInitialShift(User employee, Long shiftId, String hrEmail) {
        Shift shift = null;
        if (shiftId != null) {
            shift = shiftRepository.findById(shiftId).orElse(null);
        }
        if (shift == null) {
            shift = shiftRepository.findByShiftCode("GEN")
                    .orElse(shiftRepository.findAll().stream().findFirst().orElse(null));
        }

        if (shift != null) {
            User hr = hrEmail != null ? userRepository.findByEmail(hrEmail).orElse(null) : null;
            LocalDate today = LocalDate.now();
            List<EmployeeShiftRoster> rosters = new ArrayList<>();

            for (int i = 0; i < 7; i++) {
                rosters.add(EmployeeShiftRoster.builder()
                        .employee(employee)
                        .shift(shift)
                        .assignedDate(today.plusDays(i))
                        .assignedBy(hr)
                        .assignedAt(LocalDateTime.now())
                        .notes("Initial onboarding shift schedule")
                        .build());
            }
            rosterRepository.saveAll(rosters);
        }
    }

    // ==========================================
    // 2. EMPLOYEE EXIT & RESIGNATION LIFECYCLE
    // ==========================================
    @Transactional
    public EmployeeExitDTO submitResignation(ResignationRequest req, String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeEmail));

        Optional<EmployeeExit> existing = exitRepository.findFirstByEmployeeIdAndStatusNot(employee.getId(), "REJECTED");
        if (existing.isPresent() && !"WITHDRAWN".equalsIgnoreCase(existing.get().getStatus())) {
            throw new RuntimeException("An active separation / resignation request is already in progress.");
        }

        int noticeDays = req.getNoticePeriodDays() > 0 ? req.getNoticePeriodDays() : 30;
        LocalDate proposedLwd = req.getProposedLastWorkingDay() != null ?
                req.getProposedLastWorkingDay() : LocalDate.now().plusDays(noticeDays);

        EmployeeExit exit = EmployeeExit.builder()
                .employee(employee)
                .resignationDate(LocalDate.now())
                .proposedLastWorkingDay(proposedLwd)
                .officialLastWorkingDay(proposedLwd)
                .noticePeriodDays(noticeDays)
                .reason(req.getReason())
                .feedback(req.getFeedback())
                .status("SUBMITTED")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        EmployeeExit saved = exitRepository.save(exit);
        return mapToExitDTO(saved);
    }

    public List<EmployeeExitDTO> getAllExits(String status) {
        List<EmployeeExit> exits;
        if (status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("ALL")) {
            exits = exitRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase().trim());
        } else {
            exits = exitRepository.findAllByOrderByCreatedAtDesc();
        }
        return exits.stream().map(this::mapToExitDTO).collect(Collectors.toList());
    }

    public EmployeeExitDTO getMyExit(String employeeEmail) {
        User employee = userRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + employeeEmail));

        List<EmployeeExit> exits = exitRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId());
        if (exits.isEmpty()) return null;
        return mapToExitDTO(exits.get(0));
    }

    @Transactional
    public EmployeeExitDTO updateClearance(Long exitId, ClearanceUpdateRequest req, String hrEmail) {
        EmployeeExit exit = exitRepository.findById(exitId)
                .orElseThrow(() -> new ResourceNotFoundException("Exit record not found with id: " + exitId));

        User approver = hrEmail != null ? userRepository.findByEmail(hrEmail).orElse(null) : null;
        exit.setApprovedBy(approver);

        String dept = req.getDepartmentType() != null ? req.getDepartmentType().toUpperCase().trim() : "";

        switch (dept) {
            case "MANAGER":
                exit.setManagerClearance(req.isCleared());
                exit.setManagerClearanceNotes(req.getNotes());
                break;
            case "IT":
                exit.setItClearance(req.isCleared());
                exit.setItClearanceNotes(req.getNotes());
                break;
            case "FINANCE":
                exit.setFinanceClearance(req.isCleared());
                exit.setFinanceClearanceNotes(req.getNotes());
                if (req.getFinalSettlementAmount() != null) {
                    exit.setFinalSettlementAmount(req.getFinalSettlementAmount());
                }
                break;
            case "HR":
                exit.setHrClearance(req.isCleared());
                exit.setHrClearanceNotes(req.getNotes());
                if (req.getOfficialLastWorkingDay() != null) {
                    exit.setOfficialLastWorkingDay(req.getOfficialLastWorkingDay());
                }
                break;
        }

        // Status advancement check
        if (exit.isManagerClearance() && exit.isItClearance() && exit.isFinanceClearance() && exit.isHrClearance()) {
            exit.setStatus("CLEARANCE_PENDING");
        } else if ("SUBMITTED".equalsIgnoreCase(exit.getStatus())) {
            exit.setStatus("IN_NOTICE");
        }

        exit.setUpdatedAt(LocalDateTime.now());
        EmployeeExit saved = exitRepository.save(exit);
        return mapToExitDTO(saved);
    }

    @Transactional
    public EmployeeExitDTO finalizeRelief(Long exitId, String hrEmail) {
        EmployeeExit exit = exitRepository.findById(exitId)
                .orElseThrow(() -> new ResourceNotFoundException("Exit record not found with id: " + exitId));

        User employee = exit.getEmployee();

        // 1. Mark user as inactive (locks login and terminates directory status)
        employee.setActive(false);
        userRepository.save(employee);

        // 2. Update exit record
        exit.setStatus("RELIEVED");
        exit.setRelievedAt(LocalDateTime.now());
        exit.setRelievingLetterIssued(true);
        if (exit.getOfficialLastWorkingDay() == null) {
            exit.setOfficialLastWorkingDay(LocalDate.now());
        }
        exit.setUpdatedAt(LocalDateTime.now());

        EmployeeExit saved = exitRepository.save(exit);
        log.info("Employee {} ({}) successfully relieved from organization.", employee.getFirstName() + " " + employee.getLastName(), employee.getEmployeeCode());

        return mapToExitDTO(saved);
    }

    public RelievingLetterDTO getRelievingLetter(Long exitId) {
        EmployeeExit exit = exitRepository.findById(exitId)
                .orElseThrow(() -> new ResourceNotFoundException("Exit record not found with id: " + exitId));

        User emp = exit.getEmployee();
        String empName = (emp.getFirstName() + " " + emp.getLastName()).trim();
        String letterNo = String.format("REL/%d/%s", exit.getId(), emp.getEmployeeCode());

        return RelievingLetterDTO.builder()
                .letterNumber(letterNo)
                .employeeName(empName)
                .employeeCode(emp.getEmployeeCode())
                .designation(emp.getDesignation())
                .department(emp.getDepartment())
                .dateOfJoining(emp.getDateOfJoining())
                .dateOfRelieving(exit.getOfficialLastWorkingDay() != null ? exit.getOfficialLastWorkingDay() : LocalDate.now())
                .reason(exit.getReason())
                .authorizedSignatory("VP, People Operations & Human Resources")
                .companyName("HRMS Enterprise Technologies Ltd.")
                .issueDate(LocalDate.now())
                .build();
    }

    private EmployeeExitDTO mapToExitDTO(EmployeeExit e) {
        User emp = e.getEmployee();
        String empName = (emp.getFirstName() + " " + emp.getLastName()).trim();
        String approverName = e.getApprovedBy() != null ?
                (e.getApprovedBy().getFirstName() + " " + e.getApprovedBy().getLastName()).trim() : null;

        return EmployeeExitDTO.builder()
                .id(e.getId())
                .employeeId(emp.getId())
                .employeeCode(emp.getEmployeeCode())
                .employeeName(empName)
                .employeeEmail(emp.getEmail())
                .department(emp.getDepartment())
                .designation(emp.getDesignation())
                .dateOfJoining(emp.getDateOfJoining())
                .resignationDate(e.getResignationDate())
                .proposedLastWorkingDay(e.getProposedLastWorkingDay())
                .officialLastWorkingDay(e.getOfficialLastWorkingDay())
                .noticePeriodDays(e.getNoticePeriodDays())
                .reason(e.getReason())
                .feedback(e.getFeedback())
                .status(e.getStatus())
                .managerClearance(e.isManagerClearance())
                .managerClearanceNotes(e.getManagerClearanceNotes())
                .itClearance(e.isItClearance())
                .itClearanceNotes(e.getItClearanceNotes())
                .financeClearance(e.isFinanceClearance())
                .financeClearanceNotes(e.getFinanceClearanceNotes())
                .hrClearance(e.isHrClearance())
                .hrClearanceNotes(e.getHrClearanceNotes())
                .finalSettlementAmount(e.getFinalSettlementAmount())
                .relievingLetterIssued(e.isRelievingLetterIssued())
                .approvedByName(approverName)
                .createdAt(e.getCreatedAt())
                .relievedAt(e.getRelievedAt())
                .build();
    }
}
